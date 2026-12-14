package ru.course.cityservices.domain

import ru.course.cityservices.model.RequestResponse

data class Session(val username: String,val userId: Long,val displayName: String)
interface SessionStorePort {
    suspend fun save(session: Session)
    suspend fun load(): Session?
    suspend fun clear()
}
interface RequestStore {
    suspend fun forUser(userId: Long): List<RequestResponse>
    suspend fun put(request: RequestResponse)
    suspend fun removeLegacy(userId: Long, id: Long)
}
