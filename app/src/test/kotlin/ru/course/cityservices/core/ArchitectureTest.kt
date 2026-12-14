package ru.course.cityservices.core

import kotlinx.coroutines.*
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test
import ru.course.cityservices.analytic.*
import ru.course.cityservices.domain.*
import ru.course.cityservices.model.*
import ru.course.cityservices.network.FakeApi
import ru.course.cityservices.storage.toEntity
import ru.course.cityservices.storage.toModel
import java.io.IOException
import kotlin.time.Instant

class MemoryRequests : RequestStore {
    val records=linkedMapOf<String,RequestResponse>()
    override suspend fun forUser(userId:Long)=records.values.filter {it.userId==userId}
    override suspend fun put(request:RequestResponse) { records["${request.userId}:${if(request.delivery==DeliveryState.LEGACY_UNKNOWN) "legacy:${request.id}" else request.clientRequestId ?: "server:${request.id}"}"]=request }
    override suspend fun removeLegacy(userId:Long,id:Long) {
        records.entries.removeAll { (_,v)->v.userId==userId && v.id==id && v.delivery==DeliveryState.LEGACY_UNKNOWN }
    }
}
class MemorySessions : SessionStorePort {
    var value:Session?=null
    override suspend fun save(session:Session) { value=session }
    override suspend fun load()=value
    override suspend fun clear() { value=null }
}
class ArchitectureTest {
    private val now={Instant.fromEpochMilliseconds(1000)}
    private fun api(fail:(String,Int)->Boolean={_,_->false},advance:()->Boolean={false})=
        FakeApi(now=now,pause={},fail=fail,advance=advance)
    private fun record(user:Long=1,key:String="k",status:String="Создана")=
        RequestResponse(1,user,1,status,"Достаточный комментарий","Адрес",now(),key)
    @Test fun `full validator blocks address before side effects`()=runTest {
        val store=MemoryRequests();val repo=RequestRepository(api(),store,now,{"key"})
        assertTrue(repo.submit(1,1,"Достаточный комментарий","") is Submission.Invalid)
        assertTrue(store.records.isEmpty())
    }
    @Test fun `lost response pending survives repository restart and confirms without duplicate`()=runTest {
        val store=MemoryRequests();val backend=api(fail={op,n->op=="create" && n==1})
        val repo=RequestRepository(backend,store,now,{"key"})
        assertTrue(repo.submit(1,1,"Достаточный комментарий","Адрес") is Submission.Pending)
        assertEquals(DeliveryState.PENDING,store.records.values.single().delivery)
        RequestRepository(backend,store,now).refresh(1)
        assertEquals(1,store.records.values.count {it.clientRequestId=="key"})
        assertEquals(DeliveryState.CONFIRMED,store.records.values.first {it.clientRequestId=="key"}.delivery)
        assertEquals(1,backend.getRequests(1).count {it.clientRequestId=="key"})
    }
    @Test fun `same millisecond separate intentions retain separate identities`()=runTest {
        val store=MemoryRequests();var id=0
        val repo=RequestRepository(api(),store,now,{"key${++id}"})
        repeat(2) { assertEquals(Submission.Confirmed,repo.submit(1,1,"Достаточный комментарий","Адрес")) }
        assertEquals(2,store.records.size)
    }
    @Test fun `cancellation propagates and durable pending is retained`()=runTest {
        val backend=object:CityApi by api() {
            override suspend fun createRequest(userId:Long,serviceId:Long,comment:String,address:String,clientRequestId:String):RequestResponse {
                throw CancellationException("cancel")
            }
        }
        val store=MemoryRequests();val repo=RequestRepository(backend,store,now,{"key"})
        try { repo.submit(1,1,"Достаточный комментарий","Адрес");fail("cancel expected") }
        catch(_:CancellationException) { }
        assertEquals(DeliveryState.PENDING,store.records.values.single().delivery)
    }
    @Test fun `storage failure is not reported as network pending`()=runTest {
        val store=object:RequestStore {
            override suspend fun forUser(userId:Long)=emptyList<RequestResponse>()
            override suspend fun put(request:RequestResponse) {
                if(request.delivery==DeliveryState.CONFIRMED) throw IOException("disk")
            }
            override suspend fun removeLegacy(userId:Long,id:Long)=Unit
        }
        try { RequestRepository(api(),store,now,{"k"}).submit(1,1,"Достаточный комментарий","Адрес");fail("disk expected") }
        catch(error:IOException) { assertEquals("disk",error.message) }
    }
    @Test fun `history is owner scoped and rejects missing session`()=runTest {
        val store=MemoryRequests();store.put(record(1,"one"));store.put(record(2,"two"))
        val repo=RequestRepository(api(),store)
        assertEquals(listOf(1L),repo.history(1).map {it.userId})
        try { repo.history(-1);fail("missing owner expected") } catch(_:IllegalArgumentException) { }
    }
    @Test fun `entity roundtrip preserves identity time owner unknown status`() {
        val value=record(status="Новый неизвестный статус")
        assertEquals(value,value.toEntity().toModel())
        assertTrue(value.toEntity().key.startsWith("1:"))
    }
    @Test fun `notifications get unique identities across successive transitions`()=runTest {
        val repo=RequestRepository(api(advance={true}),MemoryRequests(),now)
        repo.refresh(1)
        val first=repo.refresh(1);val second=repo.refresh(1)
        assertTrue(first.isNotEmpty())
        val all=first+second
        assertEquals(all.size,all.map {it.id}.distinct().size)
    }
    @Test fun `controller session restore logout and read only updates`()=runTest {
        val backend=api();val sessions=MemorySessions()
        val controller=AppController(backend,sessions,RequestRepository(backend,MemoryRequests()),NoOpAnalytics())
        assertNull(controller.login("RUT","RUT"))
        assertEquals(1L,controller.state.userId)
        assertNotNull(controller.loadServices());assertEquals(8,controller.state.services.size)
        val selected=controller.state.services.first();controller.select(selected)
        assertEquals(selected,controller.state.selectedService)
        val restored=AppController(backend,sessions,RequestRepository(backend,MemoryRequests()),NoOpAnalytics())
        assertTrue(restored.restoreSession())
        controller.logout()
        assertFalse(controller.state.isLoggedIn);assertNull(sessions.value)
        assertTrue(controller.state.services.isEmpty());assertNull(controller.state.selectedService)
    }
    @Test fun `late catalog cannot publish after logout`()=runTest {
        val started=CompletableDeferred<Unit>();val release=CompletableDeferred<Unit>();val backend=api()
        val delayed=object:CityApi by backend {
            override suspend fun getServices():List<ServiceResponse> { started.complete(Unit);release.await();return backend.getServices() }
        }
        val controller=AppController(delayed,MemorySessions(),RequestRepository(delayed,MemoryRequests()),NoOpAnalytics())
        controller.login("RUT","RUT")
        val task=async {controller.loadServices()};started.await();controller.logout();release.complete(Unit);task.await()
        assertTrue(controller.state.services.isEmpty());assertFalse(controller.state.isLoggedIn)
    }
    @Test fun `analytics failure cannot turn confirmed submission into fallback`()=runTest {
        val backend=api();val store=MemoryRequests()
        val controller=AppController(backend,MemorySessions(),RequestRepository(backend,store),Analytics {_,_->throw IOException("log")})
        assertNull(controller.login("RUT","RUT"))
        assertNull(controller.submitRequest(1,"Достаточный комментарий","Адрес"))
        assertEquals(DeliveryState.CONFIRMED,store.records.values.single().delivery)
    }
    @Test fun `mark read replaces published notification value`()=runTest {
        val backend=api(advance={true});val controller=AppController(backend,MemorySessions(),RequestRepository(backend,MemoryRequests(),now),NoOpAnalytics())
        controller.login("RUT","RUT");controller.refreshRequests();controller.refreshRequests()
        val before=controller.state.notifications;assertTrue(before.isNotEmpty())
        controller.markRead(before.first().id)
        assertFalse(before.first().isRead)
        assertTrue(controller.state.notifications.first().isRead)
        assertNotSame(before,controller.state.notifications)
    }
    @Test fun `synchronizer stops after session is invalidated`()=runTest {
        val backend=api();val controller=AppController(backend,MemorySessions(),RequestRepository(backend,MemoryRequests()),NoOpAnalytics())
        controller.login("RUT","RUT");var pauses=0
        val sync=SessionSynchronizer(controller,pause={pauses++;controller.logout()})
        sync.runForSession(controller.state.sessionVersion)
        assertEquals(1,pauses)
    }
    @Test fun `legacy seed reconciles but mismatched reused server id is preserved`()=runTest {
        val backend=api();val seeds=backend.getRequests(1);val store=MemoryRequests()
        val known=seeds[0].copy(delivery=DeliveryState.LEGACY_UNKNOWN)
        val ambiguous=seeds[1].copy(comment="Иная старая заявка, id повторно использован",delivery=DeliveryState.LEGACY_UNKNOWN)
        store.put(known);store.put(ambiguous)
        val repo=RequestRepository(backend,store,now)
        repo.refresh(1)
        val rows=repo.history(1)
        assertEquals(1,rows.count {it.id==known.id})
        assertEquals(DeliveryState.CONFIRMED,rows.first {it.id==known.id}.delivery)
        assertEquals(2,rows.count {it.id==ambiguous.id})
        assertTrue(rows.any {it.id==ambiguous.id && it.delivery==DeliveryState.LEGACY_UNKNOWN && it.comment==ambiguous.comment})
    }

}
