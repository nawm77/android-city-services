package ru.course.cityservices.network

import kotlinx.coroutines.delay
import ru.course.cityservices.model.RequestResponse
import ru.course.cityservices.model.ServiceResponse
import java.io.IOException
import kotlin.random.Random
import ru.course.cityservices.domain.CityApi
import ru.course.cityservices.domain.AuthResponse
import ru.course.cityservices.domain.RequestStatus
import ru.course.cityservices.domain.StatusRules
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.milliseconds

class FakeApi(
    private val now: () -> kotlin.time.Instant = { Clock.System.now() },
    private val pause: suspend (Long) -> Unit = { delay(it.milliseconds) },
    private val fail: (String, Int) -> Boolean = { operation, call ->
        call % when(operation) { "create"->5;"services"->7;"login"->11;else->13 } == 0
    },
    private val advance: () -> Boolean = { Random.nextFloat() < 0.35f },
) : CityApi {
    private val operationCalls = mutableMapOf<String,Int>()
    private fun fails(operation: String): Boolean {
        val count=(operationCalls[operation] ?: 0)+1
        operationCalls[operation]=count
        return fail(operation,count)
    }

    private data class DemoUser(val id: Long, val displayName: String, val password: String)

    private val users = mapOf(
        "RUT" to DemoUser(id = 1L, displayName = "RUT MIIT", password = "RUT"),
    )

    private val services = listOf(
        ServiceResponse(
            id = 1L,
            title = "Уборка снега",
            description = "Сообщить о необходимости расчистки снега.",
            category = "Дороги"
        ),
        ServiceResponse(
            id = 2L,
            title = "Освещение",
            description = "Сообщить о неисправном уличном фонаре.",
            category = "Дворы"
        ),
        ServiceResponse(
            id = 3L,
            title = "Дорожное покрытие",
            description = "Сообщить о ямах и повреждениях дороги.",
            category = "Дороги"
        ),
        ServiceResponse(
            id = 4L,
            title = "Вывоз мусора",
            description = "Сообщить о переполненном контейнере.",
            category = "Дворы"
        ),
        ServiceResponse(
            id = 5L,
            title = "Водоснабжение",
            description = "Сообщить об утечке или отключении воды.",
            category = "Коммуникации"
        ),
        ServiceResponse(
            id = 6L,
            title = "Благоустройство",
            description = "Предложить улучшение двора или парка.",
            category = "Дворы"
        ),
        ServiceResponse(
            id = 7L,
            title = "Парковки",
            description = "Сообщить о нарушении правил парковки или разметки.",
            category = "Транспорт"
        ),
        ServiceResponse(
            id = 8L,
            title = "Зелёные насаждения",
            description = "Сообщить о повреждённом дереве или клумбе.",
            category = "Дворы"
        )
    )

    private val serverRequests = mutableListOf<RequestResponse>()
    private var nextServerId = 100_001L

    init {
        seedDemoRequests()
    }

    private fun seedDemoRequests() {
        val now = now()

        serverRequests += RequestResponse(
            id = nextServerId++,
            userId = 1L,
            serviceId = 1L,
            status = "В работе",
            comment = "Пункт у дома 12 не расчищен третий день.",
            address = "ул. Ленина, 12",
            createdAt = now - 3.days
        )
        serverRequests += RequestResponse(
            id = nextServerId++,
            userId = 1L,
            serviceId = 2L,
            status = "Выполнена",
            comment = "Фонарь у подъезда не горит с пятницы.",
            address = "ул. Ленина, 12",
            createdAt = now - 6.days
        )
        serverRequests += RequestResponse(
            id = nextServerId++,
            userId = 1L,
            serviceId = 4L,
            status = "Принята",
            comment = "Контейнер во дворе переполнен.",
            address = "пр. Мира, 4",
            createdAt = now - 1.days
        )
        serverRequests += RequestResponse(
            id = nextServerId++,
            userId = 2L,
            serviceId = 3L,
            status = "Создана",
            comment = "Яма на выезде со двора, примерно 40 см.",
            address = "ул. Садовая, 3",
            createdAt = now - 5.days
        )
    }

    override suspend fun login(username: String, password: String): AuthResponse {
        pause(LOGIN_DELAY)

        if (fails("login")) {
            return AuthResponse(
                success = false,
                userId = -1L,
                displayName = "",
                error = "Сервер авторизации недоступен. Попробуйте позже."
            )
        }

        val user = users[username.trim()]
            ?: return AuthResponse(
                success = false,
                userId = -1L,
                displayName = "",
                error = "Неверное имя пользователя или пароль."
            )

        if (user.password != password) {
            return AuthResponse(
                success = false,
                userId = -1L,
                displayName = "",
                error = "Неверное имя пользователя или пароль."
            )
        }

        return AuthResponse(success = true, userId = user.id, displayName = user.displayName)
    }

    override suspend fun getServices(): List<ServiceResponse> {
        pause(CATALOG_DELAY)

        if (fails("services")) {
            throw IOException("Сеть недоступна")
        }

        return services
    }

    override suspend fun getRequests(userId: Long): List<RequestResponse> {
        pause(REQUESTS_DELAY)

        if (fails("requests")) {
            throw IOException("Сеть недоступна")
        }

        advanceStatuses()
        return serverRequests.filter { request -> request.userId == userId }
    }

    override suspend fun createRequest(
        userId: Long,
        serviceId: Long,
        comment: String,
        address: String,
        clientRequestId: String
    ): RequestResponse {
        serverRequests.firstOrNull { it.userId==userId && it.clientRequestId==clientRequestId }?.let { return it }
        pause(CREATE_DELAY)
        serverRequests.firstOrNull { it.userId==userId && it.clientRequestId==clientRequestId }?.let { return it }

        if (fails("create")) {
            serverRequests += RequestResponse(
                id = nextServerId++,
                userId = userId,
                serviceId = serviceId,
                status = "Создана",
                comment = comment,
                address = address,
                createdAt = now(),
                clientRequestId = clientRequestId,
            )

            throw IOException("Тайм-аут запроса")
        }

        val created = RequestResponse(
            id = nextServerId++,
            userId = userId,
            serviceId = serviceId,
            status = "Создана",
            comment = comment,
            address = address,
            createdAt = now(),
                clientRequestId = clientRequestId,
        )
        serverRequests += created

        return created
    }

    private fun advanceStatuses() {
        

        for (i in serverRequests.indices) {
            val current = serverRequests[i]
            val status=RequestStatus.fromTitle(current.status)
            val next=status?.let { StatusRules.allowedTransitions(it).firstOrNull() }
            if (next != null && advance()) serverRequests[i]=current.copy(status=next.title)
        }
    }

    companion object {

        const val LOGIN_DELAY = 700L

        const val CATALOG_DELAY = 800L

        const val REQUESTS_DELAY = 600L

        const val CREATE_DELAY = 900L
    }
}
