package ru.course.cityservices.core

import kotlinx.coroutines.delay
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive

class SessionSynchronizer(private val controller:AppController,
    private val pause:suspend ()->Unit = { delay(30_000) }) {
    suspend fun runForSession(version:Long) {
        while(currentCoroutineContext().isActive && controller.state.isLoggedIn && controller.state.sessionVersion==version) {
            controller.refreshRequests();pause()
        }
    }
}
