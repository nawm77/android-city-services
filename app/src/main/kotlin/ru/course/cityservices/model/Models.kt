package ru.course.cityservices.model

import kotlin.time.Instant

data class ServiceResponse(val id: Long, val title: String, val description: String, val category: String)
enum class DeliveryState { PENDING, CONFIRMED, LEGACY_UNKNOWN }
data class RequestResponse(
    val id: Long, val userId: Long, val serviceId: Long, val status: String,
    val comment: String, val address: String, val createdAt: Instant,
    val clientRequestId: String? = null,
    val delivery: DeliveryState = DeliveryState.CONFIRMED,
)
data class NotificationItem(
    val id: Long, val requestId: Long, val text: String, val createdAt: Instant,
    val isRead: Boolean = false,
)
