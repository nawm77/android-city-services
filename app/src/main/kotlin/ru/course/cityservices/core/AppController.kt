package ru.course.cityservices.core

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import ru.course.cityservices.analytic.Analytics
import ru.course.cityservices.domain.Session
import ru.course.cityservices.domain.SessionStorePort
import ru.course.cityservices.domain.RequestRepository
import ru.course.cityservices.domain.Submission
import ru.course.cityservices.model.ServiceResponse
import ru.course.cityservices.domain.CityApi
import ru.course.cityservices.state.AppState

class AppController(
    private val api: CityApi,
    private val sessions: SessionStorePort,
    private val requests: RequestRepository,
    private val analytics: Analytics,
) {
    val state=AppState()
    private val sessionMutex=Mutex()
    private fun event(name:String,params:Map<String,String> = emptyMap()) {
        try { analytics.track(name,params) } catch(cancel: CancellationException) { throw cancel }
        catch(_: Exception) { /* Analytics is best effort; business data is already committed. */ }
    }
    suspend fun restoreSession(): Boolean = sessionMutex.withLock {
        try {
            val saved=sessions.load() ?: return@withLock false
            state.login(saved.userId,saved.displayName);true
        } catch(cancel:CancellationException) { throw cancel }
        catch(_:Exception) { state.reset();false }
    }
    suspend fun login(username:String,password:String):String? = sessionMutex.withLock {
        try {
            val response=api.login(username,password)
            if(!response.success) return@withLock response.error ?: "Ошибка входа"
            sessions.save(Session(username,response.userId,response.displayName))
            state.login(response.userId,response.displayName); event("login_success");null
        } catch(cancel: CancellationException) { throw cancel }
        catch(_: Exception) { "Не удалось выполнить вход. Проверьте соединение." }
    }
    suspend fun logout() = sessionMutex.withLock {
        state.reset(); sessions.clear();event("logout")
    }
    fun select(service:ServiceResponse?) { state.select(service) }
    fun markRead(id:Long) { state.markRead(id) }
    fun serviceOpened(id:Long) { event("service_opened",mapOf("id" to id.toString())) }
    suspend fun loadServices(): List<ServiceResponse>? {
        val version=state.sessionVersion
        if(!state.isLoggedIn) return null
        return try {
            val loaded=api.getServices()
            if(version==state.sessionVersion) state.catalog(loaded)
            loaded
        } catch(cancel: CancellationException) { throw cancel }
        catch(_: Exception) { if(version==state.sessionVersion) state.error("Не удалось загрузить каталог услуг");null }
    }
    suspend fun submitRequest(serviceId:Long,comment:String,address:String):String? {
        val user=state.userId
        if(!state.isLoggedIn) return "Требуется вход"
        return try {
            when(val result=requests.submit(user,serviceId,comment,address)) {
                Submission.Confirmed -> { event("request_created");null }
                is Submission.Pending -> result.message
                is Submission.Invalid -> result.errors.joinToString("\n")
            }
        } catch(cancel: CancellationException) { throw cancel }
        catch(_: Exception) { "Не удалось сохранить или подтвердить заявку. Проверьте историю перед повтором." }
    }
    suspend fun refreshRequests():String? {
        val version=state.sessionVersion;val user=state.userId
        if(!state.isLoggedIn) return null
        return try {
            val notifications=requests.refresh(user)
            if(version==state.sessionVersion) { state.addNotifications(notifications);state.error(null) }
            null
        } catch(cancel: CancellationException) { throw cancel }
        catch(_: Exception) { if(version==state.sessionVersion) state.error("Не удалось обновить заявки");"Не удалось обновить заявки" }
    }
    suspend fun loadLocalRequests() = if(state.isLoggedIn) requests.history(state.userId) else emptyList()
}
