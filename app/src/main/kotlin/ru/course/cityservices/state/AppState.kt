package ru.course.cityservices.state

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import ru.course.cityservices.model.NotificationItem
import ru.course.cityservices.model.ServiceResponse

class AppState {
    var isLoggedIn by mutableStateOf(false); private set
    var username by mutableStateOf(""); private set
    var userId by mutableLongStateOf(-1L); private set
    var services by mutableStateOf<List<ServiceResponse>>(emptyList()); private set
    var selectedService by mutableStateOf<ServiceResponse?>(null); private set
    var lastError by mutableStateOf<String?>(null); private set
    var notifications by mutableStateOf<List<NotificationItem>>(emptyList()); private set
    var sessionVersion by mutableLongStateOf(0L); private set
    internal fun login(userId: Long, displayName: String) {
        reset(); this.userId=userId; username=displayName; isLoggedIn=true
    }
    internal fun reset() {
        sessionVersion++; isLoggedIn=false; userId=-1; username=""; services=emptyList()
        selectedService=null;lastError=null;notifications=emptyList()
    }
    internal fun catalog(value: List<ServiceResponse>) { services=value;lastError=null }
    internal fun error(value: String?) { lastError=value }
    internal fun select(value: ServiceResponse?) { selectedService=value }
    internal fun addNotifications(value: List<NotificationItem>) { notifications=value+notifications }
    internal fun markRead(id: Long) { notifications=notifications.map { if(it.id==id) it.copy(isRead=true) else it } }
}
