package ru.course.cityservices

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import ru.course.cityservices.core.AppController
import ru.course.cityservices.core.SessionSynchronizer
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import ru.course.cityservices.ui.screen.LoginScreen
import ru.course.cityservices.ui.screen.NotificationsScreen
import ru.course.cityservices.ui.screen.RequestsScreen
import ru.course.cityservices.ui.screen.ServiceDetailScreen
import ru.course.cityservices.ui.screen.ServicesScreen
import kotlin.time.Duration.Companion.seconds

@Composable
fun CityServicesApp(controller:AppController, synchronizer:SessionSynchronizer) {
    var screen by remember { mutableStateOf("splash") }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        val restored = controller.restoreSession()

        screen = if (restored) "services" else "login"
    }

    val lifecycleOwner=LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner,controller.state.sessionVersion) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            if(controller.state.isLoggedIn) synchronizer.runForSession(controller.state.sessionVersion)
        }
    }

    Scaffold { innerPadding ->
        Box(modifier = Modifier.padding(paddingValues = innerPadding)) {
            when (screen) {
                "splash" -> SplashScreen()

                "login" -> LoginScreen(controller = controller, onLoggedIn = { screen = "services" })

                "services" -> ServicesScreen(controller = controller, 
                    onOpen = { service ->
                        controller.select(service)
                        screen = "service"
                    },
                    onRequests = { screen = "requests" },
                    onNotifications = { screen = "notifications" },
                    onLogout = {
                        scope.launch { try { controller.logout() } catch(cancel:kotlinx.coroutines.CancellationException) { throw cancel } catch(_:Exception) { /* UI session is already invalidated. */ } }
                        screen = "login"
                    }
                )

                "service" -> {
                    val service = controller.state.selectedService

                    if (service != null) {
                        ServiceDetailScreen(controller = controller, 
                            service = service,
                            onBack = { screen = "services" },
                            onCreated = { screen = "requests" }
                        )
                    } else {
                        screen = "services"
                    }
                }

                "requests" -> RequestsScreen(controller = controller, onBack = { screen = "services" })

                "notifications" -> NotificationsScreen(controller = controller, onBack = { screen = "services" })
            }
        }
    }
}

@Composable
private fun SplashScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}
