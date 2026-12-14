package ru.course.cityservices.core

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test
import ru.course.cityservices.analytic.NoOpAnalytics
import ru.course.cityservices.domain.RequestRepository
import ru.course.cityservices.domain.RequestStore
import ru.course.cityservices.model.RequestResponse
import ru.course.cityservices.network.FakeApi
import ru.course.cityservices.ui.screen.RequestsViewModel
import java.io.IOException
import kotlin.time.Instant

class RequestsLoadingTest {
    private val cached=RequestResponse(1,1,1,"Создана","Комментарий","Адрес",Instant.fromEpochMilliseconds(1))
    private suspend fun controller(store:RequestStore):AppController {
        val api=FakeApi(pause={},fail={_,_->false},advance={false})
        return AppController(api,MemorySessions(),RequestRepository(api,store),NoOpAnalytics()).also { it.login("RUT","RUT") }
    }
    private fun store(read:suspend ()->List<RequestResponse>)=object:RequestStore {
        override suspend fun forUser(userId:Long)=read()
        override suspend fun put(request:RequestResponse)=Unit
        override suspend fun removeLegacy(userId:Long,id:Long)=Unit
    }
    @Test fun `initial storage exception becomes visible error and loading stops`()=runTest {
        val vm=RequestsViewModel(controller(store { throw IOException("disk") }))
        vm.loadRequests()
        assertFalse(vm.loading);assertTrue(vm.requests.isEmpty())
        assertEquals("Не удалось прочитать локальные заявки. Повторите попытку.",vm.error)
    }
    @Test fun `later storage exception retains last successfully read list`()=runTest {
        var reads=0
        val vm=RequestsViewModel(controller(store { if(++reads==1) listOf(cached) else throw IOException("disk") }))
        vm.loadRequests()
        assertFalse(vm.loading);assertEquals(listOf(cached),vm.requests);assertNotNull(vm.error)
    }
    @Test fun `read cancellation propagates without user error and loading stops`()=runTest {
        val vm=RequestsViewModel(controller(store { throw CancellationException("cancel") }))
        try { vm.loadRequests();fail("cancellation expected") } catch(_:CancellationException) { }
        assertFalse(vm.loading);assertNull(vm.error)
    }
    @Test fun `stale failed read after logout cannot publish error or cached values`()=runTest {
        val started=CompletableDeferred<Unit>();val release=CompletableDeferred<Unit>()
        val controller=controller(store { started.complete(Unit);release.await();throw IOException("disk") })
        val vm=RequestsViewModel(controller)
        val task=async { vm.loadRequests() };started.await();controller.logout();release.complete(Unit);task.await()
        assertFalse(vm.loading);assertNull(vm.error);assertTrue(vm.requests.isEmpty())
    }
}
