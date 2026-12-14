package ru.course.cityservices.storage

import ru.course.cityservices.domain.RequestStore
import ru.course.cityservices.model.RequestResponse

class RoomRequestStore(private val dao: RequestDao) : RequestStore {
    override suspend fun forUser(userId: Long)=dao.forUser(userId).map { it.toModel() }
    override suspend fun put(request: RequestResponse) { dao.insert(request.toEntity()) }
    override suspend fun removeLegacy(userId:Long,id:Long) { dao.removeLegacy(userId,id) }
}
