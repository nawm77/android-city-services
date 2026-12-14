package ru.course.cityservices.network

import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test
import java.io.IOException
import kotlin.time.Instant

class FakeApiTest {
    private fun api(fail:(String,Int)->Boolean = {_,_->false})=FakeApi(
        now={Instant.fromEpochMilliseconds(1000)},pause={},fail=fail,advance={false})
    @Test fun `catalog has eight services without real delay`()=runTest {
        assertEquals(8,api().getServices().size)
    }
    @Test fun `lost response retry returns same server record`()=runTest {
        val api=api {operation,count->operation=="create" && count==1}
        try { api.createRequest(1,1,"Достаточный комментарий","Адрес","key");fail("expected timeout") }
        catch(_:IOException) { }
        val first=api.createRequest(1,1,"Достаточный комментарий","Адрес","key")
        val retry=api.createRequest(1,1,"Достаточный комментарий","Адрес","key")
        assertEquals(first.id,retry.id)
        assertEquals(1,api.getRequests(1).count { it.clientRequestId=="key" })
    }
    @Test fun `operation counters and instances are independent`()=runTest {
        val api=api {operation,count->operation=="create" && count==1}
        repeat(8) { api.getServices() }
        try { api.createRequest(1,1,"Достаточный комментарий","Адрес","key");fail("expected create failure") }
        catch(_:IOException) { }
        assertEquals(8,api().getServices().size)
    }
}
