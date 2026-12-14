package ru.course.cityservices.storage

import androidx.room.Entity
import androidx.room.PrimaryKey
import ru.course.cityservices.model.DeliveryState
import ru.course.cityservices.model.RequestResponse
import kotlin.time.Instant

@Entity(tableName="requests")
data class RequestEntity(
    @PrimaryKey val key: String,
    val id: Long, val userId: Long, val serviceId: Long, val status: String,
    val comment: String, val address: String, val createdAt: Long,
    val clientRequestId: String?, val delivery: String,
)
fun RequestResponse.toEntity()=RequestEntity(
    key="$userId:${if(delivery==DeliveryState.LEGACY_UNKNOWN) "legacy:$id" else clientRequestId ?: "server:$id"}", id=id,userId=userId,serviceId=serviceId,
    status=status,comment=comment,address=address,createdAt=createdAt.toEpochMilliseconds(),
    clientRequestId=clientRequestId,delivery=delivery.name,
)
fun RequestEntity.toModel()=RequestResponse(id,userId,serviceId,status,comment,address,
    Instant.fromEpochMilliseconds(createdAt),clientRequestId,DeliveryState.valueOf(delivery))
