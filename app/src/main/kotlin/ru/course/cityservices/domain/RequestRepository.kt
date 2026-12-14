package ru.course.cityservices.domain

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import ru.course.cityservices.model.DeliveryState
import ru.course.cityservices.model.RequestResponse
import ru.course.cityservices.model.NotificationItem
import ru.course.cityservices.domain.CityApi
import java.io.IOException
import java.util.UUID
import kotlin.time.Clock
import kotlin.time.Instant

sealed interface Submission {
    data object Confirmed: Submission
    data class Pending(val message: String): Submission
    data class Invalid(val errors: List<String>): Submission
}
class RequestRepository(
    private val api: CityApi, private val store: RequestStore,
    private val now: () -> Instant = { Clock.System.now() },
    private val newKey: () -> String = { UUID.randomUUID().toString() },
) {
    private val mutex=Mutex()
    private var nextNotificationId=0L
    suspend fun history(userId: Long): List<RequestResponse> {
        require(userId>=0) { "Требуется активная сессия" }
        return store.forUser(userId).filter { it.userId==userId }
    }
    suspend fun submit(userId: Long,serviceId: Long,comment: String,address: String): Submission = mutex.withLock {
        require(userId>=0) { "Требуется активная сессия" }
        val errors=RequestValidator.validate(comment,address)
        if(errors.isNotEmpty()) return@withLock Submission.Invalid(errors)
        val key=newKey()
        val local=RequestResponse(-now().toEpochMilliseconds(),userId,serviceId,RequestStatus.CREATED.title,
            comment,address,now(),key,DeliveryState.PENDING)
        store.put(local)
        val server=try { api.createRequest(userId,serviceId,comment,address,key) }
            catch(cancel: CancellationException) { throw cancel }
            catch(error: IOException) { return@withLock Submission.Pending("Заявка сохранена. Ожидает подтверждения отправки.") }
        require(server.userId==userId && server.clientRequestId==key) { "Несогласованный ответ сервера" }
        store.put(server.copy(delivery=DeliveryState.CONFIRMED))
        Submission.Confirmed
    }
    suspend fun refresh(userId: Long): List<NotificationItem> = mutex.withLock {
        require(userId>=0)
        history(userId).filter { it.delivery==DeliveryState.PENDING }.forEach { pending ->
            val key=requireNotNull(pending.clientRequestId)
            val server=api.createRequest(userId,pending.serviceId,pending.comment,pending.address,key)
            require(server.userId==userId && server.clientRequestId==key)
            store.put(server.copy(delivery=DeliveryState.CONFIRMED))
        }
        val before=history(userId)
        val old=before.filter { it.delivery!=DeliveryState.LEGACY_UNKNOWN }.associateBy { it.clientRequestId ?: "server:${it.id}" }
        val notices=mutableListOf<NotificationItem>()
        api.getRequests(userId).filter { it.userId==userId }.forEach { server ->
            val previous=old[server.clientRequestId ?: "server:${server.id}"]
            store.put(server.copy(delivery=DeliveryState.CONFIRMED))
            // Server ids may be reused after resetting this in-memory demo backend.
            // Reconcile only legacy rows whose stable payload also matches; retain ambiguous rows.
            if(before.any { it.delivery==DeliveryState.LEGACY_UNKNOWN && it.id==server.id &&
                it.userId==server.userId && it.serviceId==server.serviceId &&
                it.comment==server.comment && it.address==server.address }) {
                store.removeLegacy(userId,server.id)
            }
            if(previous!=null && previous.status!=server.status) notices += NotificationItem(
                id=++nextNotificationId,requestId=server.id,
                text="Статус заявки №${server.id}: ${previous.status} → ${server.status}",createdAt=now())
        }
        notices
    }
}
