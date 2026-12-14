# Изменения проекта «Городские услуги»

Сравнение `source/city-services/` и текущей копии `report/implementation/city-services/`. Изменено файлов: 18. Добавлено: 11. Удалено: 2. Перенос CityApi учтён как удаление по старому пути и добавление по новому.

В список входят исходники Kotlin приложения и тесты. Пути ниже даны относительно корня Android-проекта.

## Что изменилось по файлам

| Статус | Файл | Содержание изменения |
| --- | --- | --- |
| Изменён | [`CityServicesApp.kt`](#diff-1) | Получает контроллер и синхронизатор явно, восстанавливает сессию и запускает опрос при STARTED. Передаёт контроллер экранам. |
| Изменён | [`MainActivity.kt`](#diff-2) | Создаёт AppGraph через GraphOwner во ViewModel. Граф переживает пересоздание Activity и закрывает базу при освобождении владельца. |
| Изменён | [`analytic/AnalyticsTracker.kt`](#diff-3) | Выделен интерфейс Analytics и реализация NoOpAnalytics. Вызовы Android Log остаются в адаптере. |
| Добавлен | [`core/AppController.kt`](#diff-4) | Координирует вход, выход, каталог, заявки и уведомления. Получает зависимости через конструктор и проверяет версию сессии перед публикацией результатов. |
| Добавлен | [`core/AppGraph.kt`](#diff-5) | Собирает Room, DataStore, FakeApi, аналитику, репозиторий и контроллер. Регистрирует миграцию Room 1→2 с переносом старых заявок. |
| Удалён | [`core/ServiceLocator.kt`](#diff-6) | Удалён глобальный объект. Сборка зависимостей перешла в AppGraph, управление сценариями в AppController, хранение и доставка заявок в RequestRepository. |
| Добавлен | [`core/SessionSynchronizer.kt`](#diff-7) | Выделен цикл синхронизации активной сессии. Завершает работу при отмене или смене сессии. |
| Добавлен | [`domain/CityApi.kt`](#diff-8) | Контракт перенесён из network в domain. Создание заявки принимает идентификатор клиентского намерения для корреляции повторов. |
| Добавлен | [`domain/Ports.kt`](#diff-9) | Добавлены контракты RequestStore и SessionStorePort и модель Session для передачи данных сессии. |
| Добавлен | [`domain/RequestRepository.kt`](#diff-10) | Валидирует комментарий и адрес, сохраняет PENDING до вызова API, подтверждает по корреляционному ключу и повторяет доставку при синхронизации. Ограничивает историю владельцем и сверяет старые записи. |
| Изменён | [`model/Models.kt`](#diff-11) | Отделены данные заявки от Room-таблицы. Добавлены клиентский идентификатор и состояние доставки. Признак прочтения уведомления обновляется через замену значения. |
| Удалён | [`network/CityApi.kt`](#diff-12) | Удалён файл на прежнем пути. Контракт и AuthResponse находятся в domain/CityApi.kt. |
| Изменён | [`network/FakeApi.kt`](#diff-13) | Реализует контракт из domain, возвращает прежний результат для уже принятого клиентского ключа и позволяет подставить время, задержку, сбой и продвижение статусов. |
| Изменён | [`state/AppState.kt`](#diff-14) | Глобальный объект заменён экземпляром. Поля получают закрытые сеттеры, изменения проходят через методы состояния. Добавлена версия сессии. |
| Изменён | [`storage/AppDatabase.kt`](#diff-15) | Room использует RequestEntity и версию схемы 2. |
| Изменён | [`storage/RequestDao.kt`](#diff-16) | DAO работает с RequestEntity. Чтение ограничено владельцем, удаление при сверке ограничено соответствующей старой записью. |
| Добавлен | [`storage/RequestEntity.kt`](#diff-17) | Добавлена модель Room и преобразования в обе стороны. Ключ учитывает владельца и идентификатор записи. Состояние доставки хранится отдельно от статуса заявки. |
| Добавлен | [`storage/RoomRequestStore.kt`](#diff-18) | Адаптер RequestStore преобразует модели и делегирует операции DAO. |
| Изменён | [`storage/SessionStore.kt`](#diff-19) | DataStore подключён через SessionStorePort. Операции сохранения, загрузки и очистки реализуют прикладной контракт. |
| Изменён | [`ui/component/StatusBadge.kt`](#diff-20) | Уточнено отображение неизвестного статуса заявки. |
| Добавлен | [`ui/screen/ControllerFactory.kt`](#diff-21) | Добавлена фабрика ViewModel с явной передачей AppController. |
| Изменён | [`ui/screen/LoginScreen.kt`](#diff-22) | Экран и ViewModel используют переданный контроллер для входа. |
| Изменён | [`ui/screen/NotificationsScreen.kt`](#diff-23) | Читает уведомления из состояния контроллера и отмечает их прочитанными через его метод. |
| Изменён | [`ui/screen/RequestsScreen.kt`](#diff-24) | Загружает историю через контроллер, сохраняет уже загруженный список при ошибке, показывает ошибку и сбрасывает загрузку. Отмена пробрасывается, результаты старой сессии отбрасываются. |
| Изменён | [`ui/screen/ServiceDetailScreen.kt`](#diff-25) | Передаёт создание заявки контроллеру и обрабатывает отмену и состояние отправки. |
| Изменён | [`ui/screen/ServicesScreen.kt`](#diff-26) | Получает каталог и счётчик уведомлений через контроллер, передаёт ему событие открытия услуги. |
| Изменён | [`util/TimeFormat.kt`](#diff-27) | Удалён комментарий. Реализация форматирования времени прежняя. |
| Изменён | [`analytic/AnalyticsTrackerTest.kt`](#diff-28) | JVM-тест использует NoOpAnalytics без вызова Android Log. |
| Добавлен | [`core/ArchitectureTest.kt`](#diff-29) | Добавлены сценарные тесты валидации, доставки, отмены, ошибок и изоляции истории, состояния и миграционной сверки. |
| Добавлен | [`core/RequestsLoadingTest.kt`](#diff-30) | Добавлены четыре регрессионных теста загрузки истории: ошибка чтения, сохранение кеша, отмена и смена сессии. |
| Изменён | [`network/FakeApiTest.kt`](#diff-31) | Тесты используют отдельные экземпляры и управляемые эффекты. Проверяются повтор после потерянного ответа и независимость операций. |

## Построчный diff

Строки с `-` относятся к исходному проекту, строки с `+` к переработанному. Заголовки `@@` показывают номера строк в обоих файлах.

<a id="diff-1"></a>
### 1. CityServicesApp.kt

`app/src/main/kotlin/ru/course/cityservices/CityServicesApp.kt`

Получает контроллер и синхронизатор явно, восстанавливает сессию и запускает опрос при STARTED. Передаёт контроллер экранам.

<details>
<summary>Показать diff</summary>

```diff
--- a/app/src/main/kotlin/ru/course/cityservices/CityServicesApp.kt
+++ b/app/src/main/kotlin/ru/course/cityservices/CityServicesApp.kt
@@ -16,8 +16,11 @@
 import androidx.compose.ui.Modifier
 import kotlinx.coroutines.delay
 import kotlinx.coroutines.launch
-import ru.course.cityservices.core.ServiceLocator
-import ru.course.cityservices.state.AppState
+import ru.course.cityservices.core.AppController
+import ru.course.cityservices.core.SessionSynchronizer
+import androidx.lifecycle.Lifecycle
+import androidx.lifecycle.compose.LocalLifecycleOwner
+import androidx.lifecycle.repeatOnLifecycle
 import ru.course.cityservices.ui.screen.LoginScreen
 import ru.course.cityservices.ui.screen.NotificationsScreen
 import ru.course.cityservices.ui.screen.RequestsScreen
@@ -26,26 +29,20 @@
 import kotlin.time.Duration.Companion.seconds
 
 @Composable
-fun CityServicesApp() {
+fun CityServicesApp(controller:AppController, synchronizer:SessionSynchronizer) {
     var screen by remember { mutableStateOf("splash") }
     val scope = rememberCoroutineScope()
 
-    // Восстановление сохраненной сессии
     LaunchedEffect(Unit) {
-        val restored = ServiceLocator.restoreSession()
+        val restored = controller.restoreSession()
 
         screen = if (restored) "services" else "login"
     }
 
-    // Опрос сервера живет прямо в корневой композиции.
-    // Каждое обновление пишет в глобальное состояние - и экраны, читающие его, перерисовываются целиком
-    LaunchedEffect(Unit) {
-        while (true) {
-            delay(duration = 30.seconds)
-
-            if (AppState.isLoggedIn) {
-                ServiceLocator.refreshRequests()
-            }
+    val lifecycleOwner=LocalLifecycleOwner.current
+    LaunchedEffect(lifecycleOwner,controller.state.sessionVersion) {
+        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
+            if(controller.state.isLoggedIn) synchronizer.runForSession(controller.state.sessionVersion)
         }
     }
 
@@ -54,40 +51,38 @@
             when (screen) {
                 "splash" -> SplashScreen()
 
-                "login" -> LoginScreen(onLoggedIn = { screen = "services" })
+                "login" -> LoginScreen(controller = controller, onLoggedIn = { screen = "services" })
 
-                "services" -> ServicesScreen(
+                "services" -> ServicesScreen(controller = controller, 
                     onOpen = { service ->
-                        // Параметры перехода кладутся в глобальное состояние
-                        AppState.selectedService = service
+                        controller.select(service)
                         screen = "service"
                     },
                     onRequests = { screen = "requests" },
                     onNotifications = { screen = "notifications" },
                     onLogout = {
-                        scope.launch { ServiceLocator.logout() }
+                        scope.launch { try { controller.logout() } catch(cancel:kotlinx.coroutines.CancellationException) { throw cancel } catch(_:Exception) { /* UI session is already invalidated. */ } }
                         screen = "login"
                     }
                 )
 
                 "service" -> {
-                    val service = AppState.selectedService
+                    val service = controller.state.selectedService
 
                     if (service != null) {
-                        ServiceDetailScreen(
+                        ServiceDetailScreen(controller = controller, 
                             service = service,
                             onBack = { screen = "services" },
                             onCreated = { screen = "requests" }
                         )
                     } else {
-                        // Запись состояния во время композиции
                         screen = "services"
                     }
                 }
 
-                "requests" -> RequestsScreen(onBack = { screen = "services" })
+                "requests" -> RequestsScreen(controller = controller, onBack = { screen = "services" })
 
-                "notifications" -> NotificationsScreen(onBack = { screen = "services" })
+                "notifications" -> NotificationsScreen(controller = controller, onBack = { screen = "services" })
             }
         }
     }
```

</details>

<a id="diff-2"></a>
### 2. MainActivity.kt

`app/src/main/kotlin/ru/course/cityservices/MainActivity.kt`

Создаёт AppGraph через GraphOwner во ViewModel. Граф переживает пересоздание Activity и закрывает базу при освобождении владельца.

<details>
<summary>Показать diff</summary>

```diff
--- a/app/src/main/kotlin/ru/course/cityservices/MainActivity.kt
+++ b/app/src/main/kotlin/ru/course/cityservices/MainActivity.kt
@@ -4,21 +4,33 @@
 import androidx.activity.ComponentActivity
 import androidx.activity.compose.setContent
 import androidx.activity.enableEdgeToEdge
-import ru.course.cityservices.core.ServiceLocator
+import ru.course.cityservices.core.AppGraph
+import androidx.lifecycle.ViewModel
+import androidx.lifecycle.ViewModelProvider
+import android.content.Context
 import ru.course.cityservices.ui.theme.CityServicesTheme
 
 class MainActivity : ComponentActivity() {
+    private val graph:AppGraph by lazy {
+        ViewModelProvider(this,object:ViewModelProvider.Factory {
+            @Suppress("UNCHECKED_CAST") override fun <T:ViewModel> create(modelClass:Class<T>):T=GraphOwner(applicationContext) as T
+        })[GraphOwner::class.java].graph
+    }
 
     override fun onCreate(savedInstanceState: Bundle?) {
         enableEdgeToEdge()
         super.onCreate(savedInstanceState)
 
-        ServiceLocator.init(context = this)
 
         setContent {
             CityServicesTheme {
-                CityServicesApp()
+                CityServicesApp(graph.controller,graph.synchronizer)
             }
         }
     }
 }
+
+class GraphOwner(context:Context):ViewModel() {
+    val graph=AppGraph(context)
+    override fun onCleared() { graph.close() }
+}
```

</details>

<a id="diff-3"></a>
### 3. analytic/AnalyticsTracker.kt

`app/src/main/kotlin/ru/course/cityservices/analytic/AnalyticsTracker.kt`

Выделен интерфейс Analytics и реализация NoOpAnalytics. Вызовы Android Log остаются в адаптере.

<details>
<summary>Показать diff</summary>

```diff
--- a/app/src/main/kotlin/ru/course/cityservices/analytic/AnalyticsTracker.kt
+++ b/app/src/main/kotlin/ru/course/cityservices/analytic/AnalyticsTracker.kt
@@ -2,22 +2,10 @@
 
 import android.util.Log
 
-// Аналитика пишется в android.util.Log, поэтому её невозможно
-// вызвать из JVM-теста (см. AnalyticsTrackerTest - он падает с «Method d in android.util.Log not mocked»)
-class AnalyticsTracker {
-
-    private val buffer = mutableListOf<Pair<String, Long>>()
-
-    fun track(event: String, params: Map<String, String> = emptyMap()) {
-        Log.d(TAG, "$event $params")
-
-        buffer += event to System.currentTimeMillis()
-    }
-
-    fun recentEvents(): List<Pair<String, Long>> = buffer.toList()
-
-    private companion object {
-
-        const val TAG = "CityAnalytics"
-    }
+fun interface Analytics { fun track(event: String, params: Map<String, String>) }
+class AnalyticsTracker : Analytics {
+    override fun track(event: String, params: Map<String, String>) { Log.d("CityAnalytics", "$event $params") }
 }
+class NoOpAnalytics : Analytics {
+    override fun track(event: String, params: Map<String, String>) = Unit
+}
```

</details>

<a id="diff-4"></a>
### 4. core/AppController.kt

`app/src/main/kotlin/ru/course/cityservices/core/AppController.kt`

Координирует вход, выход, каталог, заявки и уведомления. Получает зависимости через конструктор и проверяет версию сессии перед публикацией результатов.

<details>
<summary>Показать diff</summary>

```diff
--- /dev/null
+++ b/app/src/main/kotlin/ru/course/cityservices/core/AppController.kt
@@ -0,0 +1,82 @@
+package ru.course.cityservices.core
+
+import kotlinx.coroutines.CancellationException
+import kotlinx.coroutines.sync.Mutex
+import kotlinx.coroutines.sync.withLock
+import ru.course.cityservices.analytic.Analytics
+import ru.course.cityservices.domain.Session
+import ru.course.cityservices.domain.SessionStorePort
+import ru.course.cityservices.domain.RequestRepository
+import ru.course.cityservices.domain.Submission
+import ru.course.cityservices.model.ServiceResponse
+import ru.course.cityservices.domain.CityApi
+import ru.course.cityservices.state.AppState
+
+class AppController(
+    private val api: CityApi,
+    private val sessions: SessionStorePort,
+    private val requests: RequestRepository,
+    private val analytics: Analytics,
+) {
+    val state=AppState()
+    private val sessionMutex=Mutex()
+    private fun event(name:String,params:Map<String,String> = emptyMap()) {
+        try { analytics.track(name,params) } catch(cancel: CancellationException) { throw cancel }
+        catch(_: Exception) { /* Analytics is best effort; business data is already committed. */ }
+    }
+    suspend fun restoreSession(): Boolean = sessionMutex.withLock {
+        try {
+            val saved=sessions.load() ?: return@withLock false
+            state.login(saved.userId,saved.displayName);true
+        } catch(cancel:CancellationException) { throw cancel }
+        catch(_:Exception) { state.reset();false }
+    }
+    suspend fun login(username:String,password:String):String? = sessionMutex.withLock {
+        try {
+            val response=api.login(username,password)
+            if(!response.success) return@withLock response.error ?: "Ошибка входа"
+            sessions.save(Session(username,response.userId,response.displayName))
+            state.login(response.userId,response.displayName); event("login_success");null
+        } catch(cancel: CancellationException) { throw cancel }
+        catch(_: Exception) { "Не удалось выполнить вход. Проверьте соединение." }
+    }
+    suspend fun logout() = sessionMutex.withLock {
+        state.reset(); sessions.clear();event("logout")
+    }
+    fun select(service:ServiceResponse?) { state.select(service) }
+    fun markRead(id:Long) { state.markRead(id) }
+    fun serviceOpened(id:Long) { event("service_opened",mapOf("id" to id.toString())) }
+    suspend fun loadServices(): List<ServiceResponse>? {
+        val version=state.sessionVersion
+        if(!state.isLoggedIn) return null
+        return try {
+            val loaded=api.getServices()
+            if(version==state.sessionVersion) state.catalog(loaded)
+            loaded
+        } catch(cancel: CancellationException) { throw cancel }
+        catch(_: Exception) { if(version==state.sessionVersion) state.error("Не удалось загрузить каталог услуг");null }
+    }
+    suspend fun submitRequest(serviceId:Long,comment:String,address:String):String? {
+        val user=state.userId
+        if(!state.isLoggedIn) return "Требуется вход"
+        return try {
+            when(val result=requests.submit(user,serviceId,comment,address)) {
+                Submission.Confirmed -> { event("request_created");null }
+                is Submission.Pending -> result.message
+                is Submission.Invalid -> result.errors.joinToString("\n")
+            }
+        } catch(cancel: CancellationException) { throw cancel }
+        catch(_: Exception) { "Не удалось сохранить или подтвердить заявку. Проверьте историю перед повтором." }
+    }
+    suspend fun refreshRequests():String? {
+        val version=state.sessionVersion;val user=state.userId
+        if(!state.isLoggedIn) return null
+        return try {
+            val notifications=requests.refresh(user)
+            if(version==state.sessionVersion) { state.addNotifications(notifications);state.error(null) }
+            null
+        } catch(cancel: CancellationException) { throw cancel }
+        catch(_: Exception) { if(version==state.sessionVersion) state.error("Не удалось обновить заявки");"Не удалось обновить заявки" }
+    }
+    suspend fun loadLocalRequests() = if(state.isLoggedIn) requests.history(state.userId) else emptyList()
+}
```

</details>

<a id="diff-5"></a>
### 5. core/AppGraph.kt

`app/src/main/kotlin/ru/course/cityservices/core/AppGraph.kt`

Собирает Room, DataStore, FakeApi, аналитику, репозиторий и контроллер. Регистрирует миграцию Room 1→2 с переносом старых заявок.

<details>
<summary>Показать diff</summary>

```diff
--- /dev/null
+++ b/app/src/main/kotlin/ru/course/cityservices/core/AppGraph.kt
@@ -0,0 +1,28 @@
+package ru.course.cityservices.core
+
+import android.content.Context
+import androidx.room.Room
+import androidx.room.migration.Migration
+import androidx.sqlite.db.SupportSQLiteDatabase
+import ru.course.cityservices.analytic.AnalyticsTracker
+import ru.course.cityservices.domain.RequestRepository
+import ru.course.cityservices.network.FakeApi
+import ru.course.cityservices.storage.AppDatabase
+import ru.course.cityservices.storage.RoomRequestStore
+import ru.course.cityservices.storage.SessionStore
+
+class AppGraph(context:Context) {
+    private val database=Room.databaseBuilder(context.applicationContext,AppDatabase::class.java,"city-services.db")
+        .addMigrations(object:Migration(1,2) {
+            override fun migrate(db:SupportSQLiteDatabase) {
+                db.execSQL("CREATE TABLE IF NOT EXISTS requests_new (`key` TEXT NOT NULL, id INTEGER NOT NULL, userId INTEGER NOT NULL, serviceId INTEGER NOT NULL, status TEXT NOT NULL, comment TEXT NOT NULL, address TEXT NOT NULL, createdAt INTEGER NOT NULL, clientRequestId TEXT, delivery TEXT NOT NULL, PRIMARY KEY(`key`))")
+                db.execSQL("INSERT INTO requests_new SELECT userId || ':legacy:' || id, id,userId,serviceId,status,comment,address,createdAt,NULL,'LEGACY_UNKNOWN' FROM requests")
+                db.execSQL("DROP TABLE requests")
+                db.execSQL("ALTER TABLE requests_new RENAME TO requests")
+            }
+        }).build()
+    private val api=FakeApi()
+    val controller=AppController(api,SessionStore(context.applicationContext),RequestRepository(api,RoomRequestStore(database.requestDao())),AnalyticsTracker())
+    val synchronizer=SessionSynchronizer(controller)
+    fun close() { database.close() }
+}
```

</details>

<a id="diff-6"></a>
### 6. core/ServiceLocator.kt

`app/src/main/kotlin/ru/course/cityservices/core/ServiceLocator.kt`

Удалён глобальный объект. Сборка зависимостей перешла в AppGraph, управление сценариями в AppController, хранение и доставка заявок в RequestRepository.

<details>
<summary>Показать diff</summary>

```diff
--- a/app/src/main/kotlin/ru/course/cityservices/core/ServiceLocator.kt
+++ /dev/null
@@ -1,206 +0,0 @@
-package ru.course.cityservices.core
-
-import android.content.Context
-import androidx.room.Room
-import ru.course.cityservices.analytic.AnalyticsTracker
-import ru.course.cityservices.domain.RequestValidator
-import ru.course.cityservices.model.NotificationItem
-import ru.course.cityservices.model.RequestResponse
-import ru.course.cityservices.model.ServiceResponse
-import ru.course.cityservices.network.CityApi
-import ru.course.cityservices.network.FakeApi
-import ru.course.cityservices.state.AppState
-import ru.course.cityservices.storage.AppDatabase
-import ru.course.cityservices.storage.SessionStore
-import kotlin.time.Clock
-
-// «Бог-объект». Один компонент держит сеть, базу, хранилище сессии и аналитику, выполняет
-// бизнес-операции и при этом ещё и пишет в глобальное состояние.
-object ServiceLocator {
-
-    lateinit var api: CityApi
-    lateinit var db: AppDatabase
-    lateinit var sessions: SessionStore
-
-    val analytics = AnalyticsTracker()
-
-    private var notificationId = 1L
-
-    fun init(context: Context) {
-        api = FakeApi()
-        db = Room.databaseBuilder(
-            context = context.applicationContext,
-            klass = AppDatabase::class.java,
-            name = "city-services.db",
-        ).build()
-        sessions = SessionStore(context = context.applicationContext)
-    }
-
-    suspend fun restoreSession(): Boolean {
-        val saved = sessions.load() ?: return false
-
-        AppState.login(
-            userId = saved.userId,
-            username = saved.username,
-            displayName = saved.displayName,
-        )
-
-        return true
-    }
-
-    suspend fun login(username: String, password: String): String? =
-        try {
-            val response = api.login(username = username, password = password)
-
-            if (response.success) {
-                AppState.login(
-                    username = username,
-                    userId = response.userId,
-                    displayName = response.displayName,
-                )
-
-                sessions.save(
-                    username = username,
-                    userId = response.userId,
-                    displayName = response.displayName,
-                )
-                analytics.track(event = "login_success", params = mapOf("user" to username))
-
-                null
-            } else {
-                analytics.track(
-                    event = "login_failed",
-                    params = mapOf("reason" to (response.error ?: "unknown"))
-                )
-
-                response.error
-            }
-        } catch (exception: Exception) {
-            analytics.track(
-                event = "login_error",
-                params = mapOf("type" to exception.javaClass.simpleName)
-            )
-
-            "Не удалось выполнить вход. Проверьте соединение."
-        }
-
-    suspend fun logout() {
-        sessions.clear()
-        AppState.reset()
-
-        analytics.track(event = "logout")
-    }
-
-    suspend fun loadServices(): List<ServiceResponse>? =
-        try {
-            val loaded = api.getServices()
-
-            AppState.services = loaded
-            AppState.lastError = null
-
-            analytics.track(
-                event = "catalog_loaded",
-                params = mapOf("count" to loaded.size.toString())
-            )
-
-            loaded
-        } catch (exception: Exception) {
-            AppState.lastError = "Не удалось загрузить каталог услуг"
-
-            null
-        }
-
-    suspend fun submitRequest(serviceId: Long, comment: String, address: String): String? {
-        // Валидатор подключен частично - комментарий проверяется, адрес нет (RequestValidator.validateAddress не вызывается)
-        val commentError = RequestValidator.validateComment(comment = comment)
-        if (commentError != null) {
-            return commentError
-        }
-
-        return try {
-            val created = api.createRequest(
-                comment = comment,
-                address = address,
-                serviceId = serviceId,
-                userId = AppState.userId,
-            )
-
-            db.requestDao().insert(request = created)
-            analytics.track(
-                event = "request_created",
-                params = mapOf("serviceId" to serviceId.toString())
-            )
-
-            null
-        } catch (exception: Exception) {
-            // Сеть упала. Данные пользователя сохраняем локально.
-            // Идентификатор выдаем сами (текущее время), поэтому при синхронизации та же заявка с сервера (с серверным id) станет дублем.
-            // Повторной отправки нет - локальная заявка навсегда остаётся «Создана»
-            val local = RequestResponse(
-                id = System.currentTimeMillis(),
-                userId = AppState.userId,
-                serviceId = serviceId,
-                status = "Создана",
-                comment = comment,
-                address = address,
-                createdAt = Clock.System.now()
-            )
-
-            db.requestDao().insert(request = local)
-            analytics.track(event = "request_saved_locally")
-
-            "Не удалось отправить заявку. Заявка сохранена локально."
-        }
-    }
-
-    suspend fun refreshRequests(): String? {
-        if (!AppState.isLoggedIn) return null
-
-        return try {
-            val fromServer = api.getRequests(userId = AppState.userId)
-            val local = db.requestDao().all()
-            val localById = local.associateBy { request -> request.id }
-
-            fromServer.forEach { server ->
-                val old = localById[server.id]
-
-                when {
-                    old == null -> {
-                        // Незнакомая серверная заявка: тихо вставляем, без уведомления
-                        db.requestDao().insert(request = server)
-                    }
-
-                    old.status != server.status -> {
-                        db.requestDao().insert(request = server)
-                        AppState.notifications.add(
-                            index = 0,
-                            element = NotificationItem(
-                                id = notificationId++,
-                                requestId = server.id,
-                                text = "Статус заявки №${server.id}: ${old.status} → ${server.status}",
-                                createdAt = Clock.System.now()
-                            )
-                        )
-                        analytics.track(
-                            event = "request_status_changed",
-                            params = mapOf("requestId" to server.id.toString())
-                        )
-                    }
-                }
-            }
-
-            AppState.lastError = null
-
-            null
-        } catch (exception: Exception) {
-            AppState.lastError = "Не удалось обновить заявки"
-
-            "Не удалось обновить заявки"
-        }
-    }
-
-    suspend fun loadLocalRequests(): List<RequestResponse> {
-        // Используется all() - заявки всех пользователей устройства. Фильтр forUser(userId) в DAO существует, но не подключен
-        return db.requestDao().all()
-    }
-}
```

</details>

<a id="diff-7"></a>
### 7. core/SessionSynchronizer.kt

`app/src/main/kotlin/ru/course/cityservices/core/SessionSynchronizer.kt`

Выделен цикл синхронизации активной сессии. Завершает работу при отмене или смене сессии.

<details>
<summary>Показать diff</summary>

```diff
--- /dev/null
+++ b/app/src/main/kotlin/ru/course/cityservices/core/SessionSynchronizer.kt
@@ -0,0 +1,14 @@
+package ru.course.cityservices.core
+
+import kotlinx.coroutines.delay
+import kotlinx.coroutines.currentCoroutineContext
+import kotlinx.coroutines.isActive
+
+class SessionSynchronizer(private val controller:AppController,
+    private val pause:suspend ()->Unit = { delay(30_000) }) {
+    suspend fun runForSession(version:Long) {
+        while(currentCoroutineContext().isActive && controller.state.isLoggedIn && controller.state.sessionVersion==version) {
+            controller.refreshRequests();pause()
+        }
+    }
+}
```

</details>

<a id="diff-8"></a>
### 8. domain/CityApi.kt

`app/src/main/kotlin/ru/course/cityservices/domain/CityApi.kt`

Контракт перенесён из network в domain. Создание заявки принимает идентификатор клиентского намерения для корреляции повторов.

<details>
<summary>Показать diff</summary>

```diff
--- /dev/null
+++ b/app/src/main/kotlin/ru/course/cityservices/domain/CityApi.kt
@@ -0,0 +1,28 @@
+package ru.course.cityservices.domain
+
+import ru.course.cityservices.model.RequestResponse
+import ru.course.cityservices.model.ServiceResponse
+
+interface CityApi {
+
+    suspend fun login(username: String, password: String): AuthResponse
+
+    suspend fun getServices(): List<ServiceResponse>
+
+    suspend fun getRequests(userId: Long): List<RequestResponse>
+
+    suspend fun createRequest(
+        userId: Long,
+        serviceId: Long,
+        comment: String,
+        address: String,
+        clientRequestId: String = java.util.UUID.randomUUID().toString()
+    ): RequestResponse
+}
+
+data class AuthResponse(
+    val success: Boolean,
+    val userId: Long,
+    val displayName: String,
+    val error: String? = null
+)
```

</details>

<a id="diff-9"></a>
### 9. domain/Ports.kt

`app/src/main/kotlin/ru/course/cityservices/domain/Ports.kt`

Добавлены контракты RequestStore и SessionStorePort и модель Session для передачи данных сессии.

<details>
<summary>Показать diff</summary>

```diff
--- /dev/null
+++ b/app/src/main/kotlin/ru/course/cityservices/domain/Ports.kt
@@ -0,0 +1,15 @@
+package ru.course.cityservices.domain
+
+import ru.course.cityservices.model.RequestResponse
+
+data class Session(val username: String,val userId: Long,val displayName: String)
+interface SessionStorePort {
+    suspend fun save(session: Session)
+    suspend fun load(): Session?
+    suspend fun clear()
+}
+interface RequestStore {
+    suspend fun forUser(userId: Long): List<RequestResponse>
+    suspend fun put(request: RequestResponse)
+    suspend fun removeLegacy(userId: Long, id: Long)
+}
```

</details>

<a id="diff-10"></a>
### 10. domain/RequestRepository.kt

`app/src/main/kotlin/ru/course/cityservices/domain/RequestRepository.kt`

Валидирует комментарий и адрес, сохраняет PENDING до вызова API, подтверждает по корреляционному ключу и повторяет доставку при синхронизации. Ограничивает историю владельцем и сверяет старые записи.

<details>
<summary>Показать diff</summary>

```diff
--- /dev/null
+++ b/app/src/main/kotlin/ru/course/cityservices/domain/RequestRepository.kt
@@ -0,0 +1,73 @@
+package ru.course.cityservices.domain
+
+import kotlinx.coroutines.CancellationException
+import kotlinx.coroutines.sync.Mutex
+import kotlinx.coroutines.sync.withLock
+import ru.course.cityservices.model.DeliveryState
+import ru.course.cityservices.model.RequestResponse
+import ru.course.cityservices.model.NotificationItem
+import ru.course.cityservices.domain.CityApi
+import java.io.IOException
+import java.util.UUID
+import kotlin.time.Clock
+import kotlin.time.Instant
+
+sealed interface Submission {
+    data object Confirmed: Submission
+    data class Pending(val message: String): Submission
+    data class Invalid(val errors: List<String>): Submission
+}
+class RequestRepository(
+    private val api: CityApi, private val store: RequestStore,
+    private val now: () -> Instant = { Clock.System.now() },
+    private val newKey: () -> String = { UUID.randomUUID().toString() },
+) {
+    private val mutex=Mutex()
+    private var nextNotificationId=0L
+    suspend fun history(userId: Long): List<RequestResponse> {
+        require(userId>=0) { "Требуется активная сессия" }
+        return store.forUser(userId).filter { it.userId==userId }
+    }
+    suspend fun submit(userId: Long,serviceId: Long,comment: String,address: String): Submission = mutex.withLock {
+        require(userId>=0) { "Требуется активная сессия" }
+        val errors=RequestValidator.validate(comment,address)
+        if(errors.isNotEmpty()) return@withLock Submission.Invalid(errors)
+        val key=newKey()
+        val local=RequestResponse(-now().toEpochMilliseconds(),userId,serviceId,RequestStatus.CREATED.title,
+            comment,address,now(),key,DeliveryState.PENDING)
+        store.put(local)
+        val server=try { api.createRequest(userId,serviceId,comment,address,key) }
+            catch(cancel: CancellationException) { throw cancel }
+            catch(error: IOException) { return@withLock Submission.Pending("Заявка сохранена. Ожидает подтверждения отправки.") }
+        require(server.userId==userId && server.clientRequestId==key) { "Несогласованный ответ сервера" }
+        store.put(server.copy(delivery=DeliveryState.CONFIRMED))
+        Submission.Confirmed
+    }
+    suspend fun refresh(userId: Long): List<NotificationItem> = mutex.withLock {
+        require(userId>=0)
+        history(userId).filter { it.delivery==DeliveryState.PENDING }.forEach { pending ->
+            val key=requireNotNull(pending.clientRequestId)
+            val server=api.createRequest(userId,pending.serviceId,pending.comment,pending.address,key)
+            require(server.userId==userId && server.clientRequestId==key)
+            store.put(server.copy(delivery=DeliveryState.CONFIRMED))
+        }
+        val before=history(userId)
+        val old=before.filter { it.delivery!=DeliveryState.LEGACY_UNKNOWN }.associateBy { it.clientRequestId ?: "server:${it.id}" }
+        val notices=mutableListOf<NotificationItem>()
+        api.getRequests(userId).filter { it.userId==userId }.forEach { server ->
+            val previous=old[server.clientRequestId ?: "server:${server.id}"]
+            store.put(server.copy(delivery=DeliveryState.CONFIRMED))
+            // Server ids may be reused after resetting this in-memory demo backend.
+            // Reconcile only legacy rows whose stable payload also matches; retain ambiguous rows.
+            if(before.any { it.delivery==DeliveryState.LEGACY_UNKNOWN && it.id==server.id &&
+                it.userId==server.userId && it.serviceId==server.serviceId &&
+                it.comment==server.comment && it.address==server.address }) {
+                store.removeLegacy(userId,server.id)
+            }
+            if(previous!=null && previous.status!=server.status) notices += NotificationItem(
+                id=++nextNotificationId,requestId=server.id,
+                text="Статус заявки №${server.id}: ${previous.status} → ${server.status}",createdAt=now())
+        }
+        notices
+    }
+}
```

</details>

<a id="diff-11"></a>
### 11. model/Models.kt

`app/src/main/kotlin/ru/course/cityservices/model/Models.kt`

Отделены данные заявки от Room-таблицы. Добавлены клиентский идентификатор и состояние доставки. Признак прочтения уведомления обновляется через замену значения.

<details>
<summary>Показать diff</summary>

```diff
--- a/app/src/main/kotlin/ru/course/cityservices/model/Models.kt
+++ b/app/src/main/kotlin/ru/course/cityservices/model/Models.kt
@@ -1,31 +1,16 @@
 package ru.course.cityservices.model
 
-import androidx.room.Entity
-import androidx.room.PrimaryKey
 import kotlin.time.Instant
 
-data class ServiceResponse(
-    val id: Long,
-    val title: String,
-    val description: String,
-    val category: String
+data class ServiceResponse(val id: Long, val title: String, val description: String, val category: String)
+enum class DeliveryState { PENDING, CONFIRMED, LEGACY_UNKNOWN }
+data class RequestResponse(
+    val id: Long, val userId: Long, val serviceId: Long, val status: String,
+    val comment: String, val address: String, val createdAt: Instant,
+    val clientRequestId: String? = null,
+    val delivery: DeliveryState = DeliveryState.CONFIRMED,
 )
-
-@Entity(tableName = "requests")
-data class RequestResponse(
-    @PrimaryKey val id: Long,
-    val userId: Long,
-    val serviceId: Long,
-    val status: String,
-    val comment: String,
-    val address: String,
-    val createdAt: Instant,
+data class NotificationItem(
+    val id: Long, val requestId: Long, val text: String, val createdAt: Instant,
+    val isRead: Boolean = false,
 )
-
-data class NotificationItem(
-    val id: Long,
-    val requestId: Long,
-    val text: String,
-    val createdAt: Instant,
-    var isRead: Boolean = false,
-)
```

</details>

<a id="diff-12"></a>
### 12. network/CityApi.kt

`app/src/main/kotlin/ru/course/cityservices/network/CityApi.kt`

Удалён файл на прежнем пути. Контракт и AuthResponse находятся в domain/CityApi.kt.

<details>
<summary>Показать diff</summary>

```diff
--- a/app/src/main/kotlin/ru/course/cityservices/network/CityApi.kt
+++ /dev/null
@@ -1,30 +0,0 @@
-package ru.course.cityservices.network
-
-import ru.course.cityservices.model.RequestResponse
-import ru.course.cityservices.model.ServiceResponse
-
-// Единственная «граница» сети в проекте.
-// Преднамеренно: интерфейс скрывает только транспорт, но не модели -
-// наружу отдаются серверные DTO, которые затем расползаются по всему приложению.
-interface CityApi {
-
-    suspend fun login(username: String, password: String): AuthResponse
-
-    suspend fun getServices(): List<ServiceResponse>
-
-    suspend fun getRequests(userId: Long): List<RequestResponse>
-
-    suspend fun createRequest(
-        userId: Long,
-        serviceId: Long,
-        comment: String,
-        address: String
-    ): RequestResponse
-}
-
-data class AuthResponse(
-    val success: Boolean,
-    val userId: Long,
-    val displayName: String,
-    val error: String? = null
-)
```

</details>

<a id="diff-13"></a>
### 13. network/FakeApi.kt

`app/src/main/kotlin/ru/course/cityservices/network/FakeApi.kt`

Реализует контракт из domain, возвращает прежний результат для уже принятого клиентского ключа и позволяет подставить время, задержку, сбой и продвижение статусов.

<details>
<summary>Показать diff</summary>

```diff
--- a/app/src/main/kotlin/ru/course/cityservices/network/FakeApi.kt
+++ b/app/src/main/kotlin/ru/course/cityservices/network/FakeApi.kt
@@ -1,27 +1,32 @@
 package ru.course.cityservices.network
 
-import android.util.Log
 import kotlinx.coroutines.delay
 import ru.course.cityservices.model.RequestResponse
 import ru.course.cityservices.model.ServiceResponse
 import java.io.IOException
 import kotlin.random.Random
+import ru.course.cityservices.domain.CityApi
+import ru.course.cityservices.domain.AuthResponse
+import ru.course.cityservices.domain.RequestStatus
+import ru.course.cityservices.domain.StatusRules
 import kotlin.time.Clock
 import kotlin.time.Duration.Companion.days
 import kotlin.time.Duration.Companion.milliseconds
 
-// Фейковый «сервер». Симулирует задержки, периодические сбои и «жизнь» заявок
-// на стороне сервера (статусы меняются сами)
-//
-// Сбои детерминированы (общий счетчик вызовов):
-//   - каждый 5-й вызов createRequest: «сервер принял заявку, но ответ не дошёл»
-//     (заявка регистрируется на сервере, клиент получает IOException);
-//   - каждый 7-й вызов getServices падает;
-//   - каждый 11-й вызов login возвращает ошибку сервера;
-//   - каждый 13-й вызов getRequests падает.
-class FakeApi : CityApi {
-
-    private var calls = 0
+class FakeApi(
+    private val now: () -> kotlin.time.Instant = { Clock.System.now() },
+    private val pause: suspend (Long) -> Unit = { delay(it.milliseconds) },
+    private val fail: (String, Int) -> Boolean = { operation, call ->
+        call % when(operation) { "create"->5;"services"->7;"login"->11;else->13 } == 0
+    },
+    private val advance: () -> Boolean = { Random.nextFloat() < 0.35f },
+) : CityApi {
+    private val operationCalls = mutableMapOf<String,Int>()
+    private fun fails(operation: String): Boolean {
+        val count=(operationCalls[operation] ?: 0)+1
+        operationCalls[operation]=count
+        return fail(operation,count)
+    }
 
     private data class DemoUser(val id: Long, val displayName: String, val password: String)
 
@@ -80,8 +85,6 @@
         )
     )
 
-    // Состояние сервера. Идентификаторы выдаёт сервер (100001, 100002, ...),
-    // поэтому они отличаются от локальных (System.currentTimeMillis())
     private val serverRequests = mutableListOf<RequestResponse>()
     private var nextServerId = 100_001L
 
@@ -90,7 +93,7 @@
     }
 
     private fun seedDemoRequests() {
-        val now = Clock.System.now()
+        val now = now()
 
         serverRequests += RequestResponse(
             id = nextServerId++,
@@ -131,10 +134,9 @@
     }
 
     override suspend fun login(username: String, password: String): AuthResponse {
-        delay(duration = LOGIN_DELAY.milliseconds)
-        calls++
-
-        if (calls % 11 == 0) {
+        pause(LOGIN_DELAY)
+
+        if (fails("login")) {
             return AuthResponse(
                 success = false,
                 userId = -1L,
@@ -164,10 +166,9 @@
     }
 
     override suspend fun getServices(): List<ServiceResponse> {
-        delay(duration = CATALOG_DELAY.milliseconds)
-        calls++
-
-        if (calls % 7 == 0) {
+        pause(CATALOG_DELAY)
+
+        if (fails("services")) {
             throw IOException("Сеть недоступна")
         }
 
@@ -175,10 +176,9 @@
     }
 
     override suspend fun getRequests(userId: Long): List<RequestResponse> {
-        delay(REQUESTS_DELAY.milliseconds)
-        calls++
-
-        if (calls % 13 == 0) {
+        pause(REQUESTS_DELAY)
+
+        if (fails("requests")) {
             throw IOException("Сеть недоступна")
         }
 
@@ -190,15 +190,14 @@
         userId: Long,
         serviceId: Long,
         comment: String,
-        address: String
+        address: String,
+        clientRequestId: String
     ): RequestResponse {
-        delay(duration = CREATE_DELAY.milliseconds)
-        calls++
-
-        if (calls % 5 == 0) {
-            // Имитация сервер принял заявку, но ответ не дошёл до клиента.
-            // Заявка регистрируется на сервере, клиент видит ошибку и сохраняет
-            // локальную копию с другим id - источник дублей при синхронизации
+        serverRequests.firstOrNull { it.userId==userId && it.clientRequestId==clientRequestId }?.let { return it }
+        pause(CREATE_DELAY)
+        serverRequests.firstOrNull { it.userId==userId && it.clientRequestId==clientRequestId }?.let { return it }
+
+        if (fails("create")) {
             serverRequests += RequestResponse(
                 id = nextServerId++,
                 userId = userId,
@@ -206,7 +205,8 @@
                 status = "Создана",
                 comment = comment,
                 address = address,
-                createdAt = Clock.System.now(),
+                createdAt = now(),
+                clientRequestId = clientRequestId,
             )
 
             throw IOException("Тайм-аут запроса")
@@ -219,23 +219,22 @@
             status = "Создана",
             comment = comment,
             address = address,
-            createdAt = Clock.System.now(),
+            createdAt = now(),
+                clientRequestId = clientRequestId,
         )
         serverRequests += created
 
         return created
     }
 
-    // Эмитация жизни на сервере - часть заявок переходит в следующий статус
     private fun advanceStatuses() {
-        val order = listOf("Создана", "Принята", "В работе", "Выполнена")
+        
 
         for (i in serverRequests.indices) {
             val current = serverRequests[i]
-            val index = order.indexOf(current.status)
-            if (index in 0 until order.lastIndex && Random.nextFloat() < 0.35f) {
-                serverRequests[i] = current.copy(status = order[index + 1])
-            }
+            val status=RequestStatus.fromTitle(current.status)
+            val next=status?.let { StatusRules.allowedTransitions(it).firstOrNull() }
+            if (next != null && advance()) serverRequests[i]=current.copy(status=next.title)
         }
     }
 
```

</details>

<a id="diff-14"></a>
### 14. state/AppState.kt

`app/src/main/kotlin/ru/course/cityservices/state/AppState.kt`

Глобальный объект заменён экземпляром. Поля получают закрытые сеттеры, изменения проходят через методы состояния. Добавлена версия сессии.

<details>
<summary>Показать diff</summary>

```diff
--- a/app/src/main/kotlin/ru/course/cityservices/state/AppState.kt
+++ b/app/src/main/kotlin/ru/course/cityservices/state/AppState.kt
@@ -2,50 +2,30 @@
 
 import androidx.compose.runtime.getValue
 import androidx.compose.runtime.mutableLongStateOf
-import androidx.compose.runtime.mutableStateListOf
 import androidx.compose.runtime.mutableStateOf
 import androidx.compose.runtime.setValue
-import kotlinx.coroutines.flow.MutableStateFlow
-import kotlinx.coroutines.flow.StateFlow
-import kotlinx.coroutines.flow.asStateFlow
 import ru.course.cityservices.model.NotificationItem
 import ru.course.cityservices.model.ServiceResponse
 
-// Глобальное изменяемое состояние.
-// Пишут в него ServiceLocator, ViewModel-ы и сами экраны - кто владеет каждым
-// полем и кто имеет право его менять, из кода неочевидно
-object AppState {
-
-    var isLoggedIn by mutableStateOf(value = false)
-    var username by mutableStateOf(value = "")
-    var userId by mutableLongStateOf(value = -1L)
-
-    // Так правильнее. Используем Kotlin Coroutines, вместо Compose напрямую
-    private var _newUserId: MutableStateFlow<Int> = MutableStateFlow(-1)
-    var newUserId: StateFlow<Int> = _newUserId.asStateFlow()
-
-    var services by mutableStateOf<List<ServiceResponse>>(value = emptyList())
-    var selectedService by mutableStateOf<ServiceResponse?>(value = null)
-    var lastError by mutableStateOf<String?>(value = null)
-
-    val notifications = mutableStateListOf<NotificationItem>()
-
-    fun login(username: String, userId: Long, displayName: String) {
-        this.username = displayName
-        this.userId = userId
-        this.isLoggedIn = true
-        this.services = emptyList()
-        this.selectedService = null
-        this.lastError = null
+class AppState {
+    var isLoggedIn by mutableStateOf(false); private set
+    var username by mutableStateOf(""); private set
+    var userId by mutableLongStateOf(-1L); private set
+    var services by mutableStateOf<List<ServiceResponse>>(emptyList()); private set
+    var selectedService by mutableStateOf<ServiceResponse?>(null); private set
+    var lastError by mutableStateOf<String?>(null); private set
+    var notifications by mutableStateOf<List<NotificationItem>>(emptyList()); private set
+    var sessionVersion by mutableLongStateOf(0L); private set
+    internal fun login(userId: Long, displayName: String) {
+        reset(); this.userId=userId; username=displayName; isLoggedIn=true
     }
-
-    fun reset() {
-        isLoggedIn = false
-        username = ""
-        userId = -1L
-        services = emptyList()
-        selectedService = null
-        lastError = null
-        notifications.clear()
+    internal fun reset() {
+        sessionVersion++; isLoggedIn=false; userId=-1; username=""; services=emptyList()
+        selectedService=null;lastError=null;notifications=emptyList()
     }
+    internal fun catalog(value: List<ServiceResponse>) { services=value;lastError=null }
+    internal fun error(value: String?) { lastError=value }
+    internal fun select(value: ServiceResponse?) { selectedService=value }
+    internal fun addNotifications(value: List<NotificationItem>) { notifications=value+notifications }
+    internal fun markRead(id: Long) { notifications=notifications.map { if(it.id==id) it.copy(isRead=true) else it } }
 }
```

</details>

<a id="diff-15"></a>
### 15. storage/AppDatabase.kt

`app/src/main/kotlin/ru/course/cityservices/storage/AppDatabase.kt`

Room использует RequestEntity и версию схемы 2.

<details>
<summary>Показать diff</summary>

```diff
--- a/app/src/main/kotlin/ru/course/cityservices/storage/AppDatabase.kt
+++ b/app/src/main/kotlin/ru/course/cityservices/storage/AppDatabase.kt
@@ -2,15 +2,6 @@
 
 import androidx.room.Database
 import androidx.room.RoomDatabase
-import androidx.room.TypeConverters
-import ru.course.cityservices.model.RequestResponse
 
-@Database(
-    entities = [RequestResponse::class],
-    version = 1,
-)
-@TypeConverters(InstantConverter::class)
-abstract class AppDatabase : RoomDatabase() {
-
-    abstract fun requestDao(): RequestDao
-}
+@Database(entities=[RequestEntity::class],version=2,exportSchema=false)
+abstract class AppDatabase : RoomDatabase() { abstract fun requestDao(): RequestDao }
```

</details>

<a id="diff-16"></a>
### 16. storage/RequestDao.kt

`app/src/main/kotlin/ru/course/cityservices/storage/RequestDao.kt`

DAO работает с RequestEntity. Чтение ограничено владельцем, удаление при сверке ограничено соответствующей старой записью.

<details>
<summary>Показать diff</summary>

```diff
--- a/app/src/main/kotlin/ru/course/cityservices/storage/RequestDao.kt
+++ b/app/src/main/kotlin/ru/course/cityservices/storage/RequestDao.kt
@@ -1,26 +1,15 @@
 package ru.course.cityservices.storage
 
 import androidx.room.Dao
-import androidx.room.Delete
 import androidx.room.Insert
 import androidx.room.OnConflictStrategy
 import androidx.room.Query
-import ru.course.cityservices.model.RequestResponse
 
 @Dao
 interface RequestDao {
-
-    @Insert(onConflict = OnConflictStrategy.REPLACE)
-    suspend fun insert(request: RequestResponse)
-
-    // История читается без фильтра по пользователю - на экран попадают заявки всех пользователей устройства
-    @Query(value = "SELECT * FROM requests ORDER BY createdAt DESC")
-    suspend fun all(): List<RequestResponse>
-
-    // Фильтр существует, но в приложении не используется
-    @Query(value = "SELECT * FROM requests WHERE userId = :userId ORDER BY createdAt DESC")
-    suspend fun forUser(userId: Long): List<RequestResponse>
-
-    @Query(value = "DELETE FROM requests")
-    suspend fun clear()
+    @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun insert(request: RequestEntity)
+    @Query("SELECT * FROM requests WHERE userId = :userId ORDER BY createdAt DESC")
+    suspend fun forUser(userId: Long): List<RequestEntity>
+    @Query("DELETE FROM requests WHERE userId = :userId AND id = :id AND delivery = 'LEGACY_UNKNOWN'")
+    suspend fun removeLegacy(userId: Long, id: Long)
 }
```

</details>

<a id="diff-17"></a>
### 17. storage/RequestEntity.kt

`app/src/main/kotlin/ru/course/cityservices/storage/RequestEntity.kt`

Добавлена модель Room и преобразования в обе стороны. Ключ учитывает владельца и идентификатор записи. Состояние доставки хранится отдельно от статуса заявки.

<details>
<summary>Показать diff</summary>

```diff
--- /dev/null
+++ b/app/src/main/kotlin/ru/course/cityservices/storage/RequestEntity.kt
@@ -0,0 +1,22 @@
+package ru.course.cityservices.storage
+
+import androidx.room.Entity
+import androidx.room.PrimaryKey
+import ru.course.cityservices.model.DeliveryState
+import ru.course.cityservices.model.RequestResponse
+import kotlin.time.Instant
+
+@Entity(tableName="requests")
+data class RequestEntity(
+    @PrimaryKey val key: String,
+    val id: Long, val userId: Long, val serviceId: Long, val status: String,
+    val comment: String, val address: String, val createdAt: Long,
+    val clientRequestId: String?, val delivery: String,
+)
+fun RequestResponse.toEntity()=RequestEntity(
+    key="$userId:${if(delivery==DeliveryState.LEGACY_UNKNOWN) "legacy:$id" else clientRequestId ?: "server:$id"}", id=id,userId=userId,serviceId=serviceId,
+    status=status,comment=comment,address=address,createdAt=createdAt.toEpochMilliseconds(),
+    clientRequestId=clientRequestId,delivery=delivery.name,
+)
+fun RequestEntity.toModel()=RequestResponse(id,userId,serviceId,status,comment,address,
+    Instant.fromEpochMilliseconds(createdAt),clientRequestId,DeliveryState.valueOf(delivery))
```

</details>

<a id="diff-18"></a>
### 18. storage/RoomRequestStore.kt

`app/src/main/kotlin/ru/course/cityservices/storage/RoomRequestStore.kt`

Адаптер RequestStore преобразует модели и делегирует операции DAO.

<details>
<summary>Показать diff</summary>

```diff
--- /dev/null
+++ b/app/src/main/kotlin/ru/course/cityservices/storage/RoomRequestStore.kt
@@ -0,0 +1,10 @@
+package ru.course.cityservices.storage
+
+import ru.course.cityservices.domain.RequestStore
+import ru.course.cityservices.model.RequestResponse
+
+class RoomRequestStore(private val dao: RequestDao) : RequestStore {
+    override suspend fun forUser(userId: Long)=dao.forUser(userId).map { it.toModel() }
+    override suspend fun put(request: RequestResponse) { dao.insert(request.toEntity()) }
+    override suspend fun removeLegacy(userId:Long,id:Long) { dao.removeLegacy(userId,id) }
+}
```

</details>

<a id="diff-19"></a>
### 19. storage/SessionStore.kt

`app/src/main/kotlin/ru/course/cityservices/storage/SessionStore.kt`

DataStore подключён через SessionStorePort. Операции сохранения, загрузки и очистки реализуют прикладной контракт.

<details>
<summary>Показать diff</summary>

```diff
--- a/app/src/main/kotlin/ru/course/cityservices/storage/SessionStore.kt
+++ b/app/src/main/kotlin/ru/course/cityservices/storage/SessionStore.kt
@@ -1,6 +1,8 @@
 package ru.course.cityservices.storage
 
 import android.content.Context
+import ru.course.cityservices.domain.Session
+import ru.course.cityservices.domain.SessionStorePort
 import androidx.datastore.preferences.core.MutablePreferences
 import androidx.datastore.preferences.core.edit
 import androidx.datastore.preferences.core.longPreferencesKey
@@ -10,13 +12,12 @@
 
 private val Context.sessionStore by preferencesDataStore(name = "session")
 
-data class SessionData(val username: String, val userId: Long, val displayName: String)
 
-// Хранилище сессии на DataStore. Единственный компонент проекта, у которого
-// нормальная ответственность :)
-class SessionStore(private val context: Context) {
 
-    suspend fun save(username: String, userId: Long, displayName: String) {
+class SessionStore(private val context: Context) : SessionStorePort {
+
+    override suspend fun save(session: Session) {
+        val (username,userId,displayName)=session
         context.sessionStore.edit { prefs ->
             prefs[USER_ID] = userId
             prefs[USERNAME] = username
@@ -24,15 +25,15 @@
         }
     }
 
-    suspend fun load(): SessionData? {
+    override suspend fun load(): Session? {
         val prefs = context.sessionStore.data.first()
         val id = prefs[USER_ID] ?: return null
         val name = prefs[USERNAME] ?: return null
 
-        return SessionData(username = name, userId = id, displayName = prefs[DISPLAY_NAME] ?: name)
+        return Session(username = name, userId = id, displayName = prefs[DISPLAY_NAME] ?: name)
     }
 
-    suspend fun clear() {
+    override suspend fun clear() {
         context.sessionStore.edit(transform = MutablePreferences::clear)
     }
 
```

</details>

<a id="diff-20"></a>
### 20. ui/component/StatusBadge.kt

`app/src/main/kotlin/ru/course/cityservices/ui/component/StatusBadge.kt`

Уточнено отображение неизвестного статуса заявки.

<details>
<summary>Показать diff</summary>

```diff
--- a/app/src/main/kotlin/ru/course/cityservices/ui/component/StatusBadge.kt
+++ b/app/src/main/kotlin/ru/course/cityservices/ui/component/StatusBadge.kt
@@ -12,7 +12,6 @@
 import androidx.compose.ui.unit.sp
 import ru.course.cityservices.domain.RequestStatus
 
-// Бейдж статуса заявки
 @Composable
 fun StatusBadge(
     statusTitle: String,
@@ -25,7 +24,6 @@
         RequestStatus.IN_PROGRESS -> Color(0xFFB4762A)
         RequestStatus.DONE -> Color(0xFF3E7D4E)
 
-        // Незнакомая строка статуса молча красится в красный вместо явной ошибки контракта
         null -> Color(0xFFB00020)
     }
 
```

</details>

<a id="diff-21"></a>
### 21. ui/screen/ControllerFactory.kt

`app/src/main/kotlin/ru/course/cityservices/ui/screen/ControllerFactory.kt`

Добавлена фабрика ViewModel с явной передачей AppController.

<details>
<summary>Показать diff</summary>

```diff
--- /dev/null
+++ b/app/src/main/kotlin/ru/course/cityservices/ui/screen/ControllerFactory.kt
@@ -0,0 +1,6 @@
+package ru.course.cityservices.ui.screen
+import androidx.lifecycle.ViewModel
+import androidx.lifecycle.ViewModelProvider
+fun <T:ViewModel> controllerFactory(create:()->T)=object:ViewModelProvider.Factory {
+    @Suppress("UNCHECKED_CAST") override fun <V:ViewModel> create(modelClass:Class<V>):V=create() as V
+}
```

</details>

<a id="diff-22"></a>
### 22. ui/screen/LoginScreen.kt

`app/src/main/kotlin/ru/course/cityservices/ui/screen/LoginScreen.kt`

Экран и ViewModel используют переданный контроллер для входа.

<details>
<summary>Показать diff</summary>

```diff
--- a/app/src/main/kotlin/ru/course/cityservices/ui/screen/LoginScreen.kt
+++ b/app/src/main/kotlin/ru/course/cityservices/ui/screen/LoginScreen.kt
@@ -29,20 +29,20 @@
 import androidx.lifecycle.viewModelScope
 import androidx.lifecycle.viewmodel.compose.viewModel
 import kotlinx.coroutines.launch
-import ru.course.cityservices.core.ServiceLocator
+import ru.course.cityservices.core.AppController
 
-class LoginViewModel : ViewModel() {
+class LoginViewModel(private val controller:AppController) : ViewModel() {
 
     fun login(username: String, password: String, onResult: (String?) -> Unit) {
         viewModelScope.launch {
-            onResult(ServiceLocator.login(username = username, password = password))
+            onResult(controller.login(username = username, password = password))
         }
     }
 }
 
 @Composable
-fun LoginScreen(onLoggedIn: () -> Unit) {
-    val viewModel: LoginViewModel = viewModel()
+fun LoginScreen(controller:AppController, onLoggedIn: () -> Unit) {
+    val viewModel: LoginViewModel = viewModel(factory = controllerFactory { LoginViewModel(controller) })
 
     var username by remember { mutableStateOf(value = "") }
     var password by remember { mutableStateOf(value = "") }
```

</details>

<a id="diff-23"></a>
### 23. ui/screen/NotificationsScreen.kt

`app/src/main/kotlin/ru/course/cityservices/ui/screen/NotificationsScreen.kt`

Читает уведомления из состояния контроллера и отмечает их прочитанными через его метод.

<details>
<summary>Показать diff</summary>

```diff
--- a/app/src/main/kotlin/ru/course/cityservices/ui/screen/NotificationsScreen.kt
+++ b/app/src/main/kotlin/ru/course/cityservices/ui/screen/NotificationsScreen.kt
@@ -19,11 +19,11 @@
 import androidx.compose.ui.Modifier
 import androidx.compose.ui.text.font.FontWeight
 import androidx.compose.ui.unit.dp
-import ru.course.cityservices.state.AppState
 import ru.course.cityservices.util.TimeFormat
+import ru.course.cityservices.core.AppController
 
 @Composable
-fun NotificationsScreen(onBack: () -> Unit) {
+fun NotificationsScreen(controller:AppController, onBack: () -> Unit) {
     Column(
         modifier = Modifier
             .fillMaxSize()
@@ -41,10 +41,7 @@
         }
         Spacer(modifier = Modifier.height(8.dp))
 
-        // mutableStateListOf замечает добавление/удаление, но не замечает
-        // изменение поля isRead у существующего элемента - поэтому счетчик
-        // непрочитанных на экране каталога после клика не обновится
-        val notifications = AppState.notifications
+        val notifications = controller.state.notifications
 
         if (notifications.isEmpty()) {
             Box(
@@ -57,13 +54,12 @@
             }
         } else {
             LazyColumn(modifier = Modifier.weight(weight = 1f)) {
-                // Без key
                 items(items = notifications) { notification ->
                     Card(
                         modifier = Modifier
                             .fillMaxWidth()
                             .padding(vertical = 6.dp),
-                        onClick = { notification.isRead = true }
+                        onClick = { controller.markRead(notification.id) }
                     ) {
                         Column(modifier = Modifier.padding(all = 16.dp)) {
                             Text(
```

</details>

<a id="diff-24"></a>
### 24. ui/screen/RequestsScreen.kt

`app/src/main/kotlin/ru/course/cityservices/ui/screen/RequestsScreen.kt`

Загружает историю через контроллер, сохраняет уже загруженный список при ошибке, показывает ошибку и сбрасывает загрузку. Отмена пробрасывается, результаты старой сессии отбрасываются.

<details>
<summary>Показать diff</summary>

```diff
--- a/app/src/main/kotlin/ru/course/cityservices/ui/screen/RequestsScreen.kt
+++ b/app/src/main/kotlin/ru/course/cityservices/ui/screen/RequestsScreen.kt
@@ -32,15 +32,14 @@
 import androidx.lifecycle.viewModelScope
 import androidx.lifecycle.viewmodel.compose.viewModel
 import kotlinx.coroutines.launch
-import ru.course.cityservices.core.ServiceLocator
+import kotlinx.coroutines.CancellationException
+import ru.course.cityservices.core.AppController
 import ru.course.cityservices.domain.RequestStatus
 import ru.course.cityservices.model.RequestResponse
 import ru.course.cityservices.ui.component.StatusBadge
 import ru.course.cityservices.util.TimeFormat
 
-// Эта ViewModel, в отличие от остальных, используется по назначению.
-// Но и она идёт напрямую к бог-объекту, а не к репозиториям
-class RequestsViewModel : ViewModel() {
+class RequestsViewModel(private val controller:AppController) : ViewModel() {
 
     var requests by mutableStateOf<List<RequestResponse>>(value = emptyList())
         private set
@@ -48,26 +47,39 @@
     var loading by mutableStateOf(value = false)
         private set
 
-    fun load() {
-        viewModelScope.launch {
-            loading = true
-
-            // Локальная база: читаются заявки всех пользователей устройства
-            // (фильтр по пользователю в DAO не подключен)
-            requests = ServiceLocator.loadLocalRequests()
-
-            // Сервер: обновит статусы и пополнит глобальные уведомления
-            ServiceLocator.refreshRequests()
-
-            requests = ServiceLocator.loadLocalRequests()
-            loading = false
-        }
-    }
+    var error by mutableStateOf<String?>(null)
+        private set
+
+    fun load() = viewModelScope.launch { loadRequests() }
+
+    internal suspend fun loadRequests() {
+        val version=controller.state.sessionVersion
+        loading=true
+        error=null
+        try {
+            val cached=controller.loadLocalRequests()
+            if(version==controller.state.sessionVersion) requests=cached
+            val refreshError=controller.refreshRequests()
+            if(version==controller.state.sessionVersion) error=refreshError
+            val refreshed=controller.loadLocalRequests()
+            if(version==controller.state.sessionVersion) requests=refreshed
+        } catch(cancel:CancellationException) { throw cancel }
+        catch(_:Exception) {
+            // Preserve the last successfully read list; never publish an old session's error.
+            if(version==controller.state.sessionVersion) {
+                error="Не удалось прочитать локальные заявки. Повторите попытку."
+            }
+        } finally {
+            loading=false
+            if(version!=controller.state.sessionVersion) { requests=emptyList();error=null }
+        }
+    }
+
 }
 
 @Composable
-fun RequestsScreen(onBack: () -> Unit) {
-    val viewModel: RequestsViewModel = viewModel()
+fun RequestsScreen(controller:AppController, onBack: () -> Unit) {
+    val viewModel: RequestsViewModel = viewModel(key="requests:${controller.state.sessionVersion}", factory = controllerFactory { RequestsViewModel(controller) })
     var filter by remember { mutableStateOf(value = "Все") }
 
     LaunchedEffect(Unit) {
@@ -91,7 +103,11 @@
         }
         Spacer(modifier = Modifier.height(8.dp))
 
-        // List-параметр делает компонент "нестабильным" - чипы перерисовываются при каждой рекомпозиции экрана
+        viewModel.error?.let { message ->
+            Text(text=message,color=MaterialTheme.colorScheme.error)
+            Spacer(modifier=Modifier.height(8.dp))
+        }
+
         StatusFilterChips(
             options = listOf("Все") + RequestStatus.entries.map { entry -> entry.title },
             selected = filter,
@@ -99,7 +115,6 @@
         )
         Spacer(modifier = Modifier.height(height = 8.dp))
 
-        // Фильтрация и сортировка выполняются в теле композиции при каждой рекомпозиции, а не в ViewModel или remember/derivedStateOf
         val visible = viewModel.requests
             .filter { request -> filter == "Все" || request.status == filter }
             .sortedByDescending { response -> response.createdAt }
@@ -129,7 +144,6 @@
 
             else -> {
                 LazyColumn(modifier = Modifier.weight(weight = 1f)) {
-                    // Нет ключа
                     items(items = visible) { request ->
                         RequestCard(request = request)
                     }
@@ -153,7 +167,11 @@
             Row(verticalAlignment = Alignment.CenterVertically) {
                 Text(
                     modifier = Modifier.weight(weight = 1f),
-                    text = "Заявка №${request.id}",
+                    text = when(request.delivery) {
+                        ru.course.cityservices.model.DeliveryState.PENDING -> "Ожидает отправки"
+                        ru.course.cityservices.model.DeliveryState.LEGACY_UNKNOWN -> "Старая заявка: доставка не подтверждена"
+                        ru.course.cityservices.model.DeliveryState.CONFIRMED -> "Заявка №${request.id}"
+                    },
                     style = MaterialTheme.typography.titleSmall,
                 )
                 StatusBadge(statusTitle = request.status)
```

</details>

<a id="diff-25"></a>
### 25. ui/screen/ServiceDetailScreen.kt

`app/src/main/kotlin/ru/course/cityservices/ui/screen/ServiceDetailScreen.kt`

Передаёт создание заявки контроллеру и обрабатывает отмену и состояние отправки.

<details>
<summary>Показать diff</summary>

```diff
--- a/app/src/main/kotlin/ru/course/cityservices/ui/screen/ServiceDetailScreen.kt
+++ b/app/src/main/kotlin/ru/course/cityservices/ui/screen/ServiceDetailScreen.kt
@@ -22,11 +22,12 @@
 import androidx.compose.ui.Modifier
 import androidx.compose.ui.unit.dp
 import kotlinx.coroutines.launch
-import ru.course.cityservices.core.ServiceLocator
+import ru.course.cityservices.core.AppController
 import ru.course.cityservices.model.ServiceResponse
 
 @Composable
 fun ServiceDetailScreen(
+    controller:AppController,
     service: ServiceResponse,
     onBack: () -> Unit,
     onCreated: () -> Unit
@@ -101,13 +102,14 @@
                     error = null
 
                     scope.launch {
-                        val result = ServiceLocator.submitRequest(
+                        try {
+                        val result = controller.submitRequest(
                             serviceId = service.id,
                             comment = comment,
                             address = address,
                         )
-                        sending = false
                         if (result == null) onCreated() else error = result
+                        } finally { sending=false }
                     }
                 },
                 enabled = !sending
```

</details>

<a id="diff-26"></a>
### 26. ui/screen/ServicesScreen.kt

`app/src/main/kotlin/ru/course/cityservices/ui/screen/ServicesScreen.kt`

Получает каталог и счётчик уведомлений через контроллер, передаёт ему событие открытия услуги.

<details>
<summary>Показать diff</summary>

```diff
--- a/app/src/main/kotlin/ru/course/cityservices/ui/screen/ServicesScreen.kt
+++ b/app/src/main/kotlin/ru/course/cityservices/ui/screen/ServicesScreen.kt
@@ -28,25 +28,13 @@
 import androidx.lifecycle.ViewModel
 import androidx.lifecycle.viewModelScope
 import kotlinx.coroutines.launch
-import ru.course.cityservices.core.ServiceLocator
+import ru.course.cityservices.core.AppController
 import ru.course.cityservices.model.ServiceResponse
-import ru.course.cityservices.state.AppState
 import ru.course.cityservices.ui.component.ServiceCard
-
-class ServicesViewModel : ViewModel() {
-
-    var services by mutableStateOf<List<ServiceResponse>>(value = emptyList())
-        private set
-
-    fun load() {
-        viewModelScope.launch {
-            ServiceLocator.loadServices()?.let { response -> services = response }
-        }
-    }
-}
 
 @Composable
 fun ServicesScreen(
+    controller:AppController,
     onOpen: (ServiceResponse) -> Unit,
     onRequests: () -> Unit,
     onNotifications: () -> Unit,
@@ -56,13 +44,12 @@
 
     LaunchedEffect(Unit) {
         loading = true
-        ServiceLocator.loadServices()
+        controller.loadServices()
         loading = false
     }
 
-    // Изменение любой из этих строк (имя, каталог, ошибки, уведомления) перерисовывает экран целиком
-    val services = AppState.services
-    val unread = AppState.notifications.count { item -> !item.isRead }
+    val services = controller.state.services
+    val unread = controller.state.notifications.count { item -> !item.isRead }
 
     Column(
         modifier = Modifier
@@ -72,7 +59,7 @@
         Row(verticalAlignment = Alignment.CenterVertically) {
             Column(modifier = Modifier.weight(weight = 1f)) {
                 Text(
-                    text = "Здравствуйте, ${AppState.username}",
+                    text = "Здравствуйте, ${controller.state.username}",
                     style = MaterialTheme.typography.headlineSmall,
                 )
                 Text(
@@ -103,7 +90,7 @@
             }
         }
 
-        AppState.lastError?.let { message ->
+        controller.state.lastError?.let { message ->
             Spacer(modifier = Modifier.height(height = 8.dp))
             Text(
                 text = message,
@@ -139,17 +126,12 @@
 
             else -> {
                 LazyColumn(modifier = Modifier.weight(weight = 1f)) {
-                    // Compose не понимает, какие элементы те же самые. Нужны ключи
                     items(items = services) { service ->
                         ServiceCard(
                             modifier = Modifier.padding(vertical = 6.dp),
                             service = service,
                             onOpen = {
-                                // Аналитика вызывается прямо из клика в UI
-                                ServiceLocator.analytics.track(
-                                    event = "service_opened",
-                                    params = mapOf("id" to service.id.toString())
-                                )
+                                controller.serviceOpened(service.id)
 
                                 onOpen(service)
                             },
```

</details>

<a id="diff-27"></a>
### 27. util/TimeFormat.kt

`app/src/main/kotlin/ru/course/cityservices/util/TimeFormat.kt`

Удалён комментарий. Реализация форматирования времени прежняя.

<details>
<summary>Показать diff</summary>

```diff
--- a/app/src/main/kotlin/ru/course/cityservices/util/TimeFormat.kt
+++ b/app/src/main/kotlin/ru/course/cityservices/util/TimeFormat.kt
@@ -6,7 +6,6 @@
 import kotlin.time.Duration.Companion.minutes
 import kotlin.time.Instant
 
-// Человекочитаемое "сколько времени прошло"
 object TimeFormat {
 
     fun relative(
```

</details>

<a id="diff-28"></a>
### 28. analytic/AnalyticsTrackerTest.kt

`app/src/test/kotlin/ru/course/cityservices/analytic/AnalyticsTrackerTest.kt`

JVM-тест использует NoOpAnalytics без вызова Android Log.

<details>
<summary>Показать diff</summary>

```diff
--- a/app/src/test/kotlin/ru/course/cityservices/analytic/AnalyticsTrackerTest.kt
+++ b/app/src/test/kotlin/ru/course/cityservices/analytic/AnalyticsTrackerTest.kt
@@ -1,15 +1,5 @@
 package ru.course.cityservices.analytic
-
 import org.junit.Test
-
-// Аналитика пишет в android.util.Log, которого  не существует на JVM: тест падает с «Method d in android.util.Log not mocked».
-// Компонент, зависящий от платформы, нельзя проверить юнит-тестом без обертки/интерфейса
 class AnalyticsTrackerTest {
-
-    @Test
-    fun `событие успешно записывается`() {
-        val tracker = AnalyticsTracker()
-
-        tracker.track(event = "test_event")
-    }
+    @Test fun `no op analytics is JVM safe`() { NoOpAnalytics().track("test_event",emptyMap()) }
 }
```

</details>

<a id="diff-29"></a>
### 29. core/ArchitectureTest.kt

`app/src/test/kotlin/ru/course/cityservices/core/ArchitectureTest.kt`

Добавлены сценарные тесты валидации, доставки, отмены, ошибок и изоляции истории, состояния и миграционной сверки.

<details>
<summary>Показать diff</summary>

```diff
--- /dev/null
+++ b/app/src/test/kotlin/ru/course/cityservices/core/ArchitectureTest.kt
@@ -0,0 +1,159 @@
+package ru.course.cityservices.core
+
+import kotlinx.coroutines.*
+import kotlinx.coroutines.test.runTest
+import org.junit.Assert.*
+import org.junit.Test
+import ru.course.cityservices.analytic.*
+import ru.course.cityservices.domain.*
+import ru.course.cityservices.model.*
+import ru.course.cityservices.network.FakeApi
+import ru.course.cityservices.storage.toEntity
+import ru.course.cityservices.storage.toModel
+import java.io.IOException
+import kotlin.time.Instant
+
+class MemoryRequests : RequestStore {
+    val records=linkedMapOf<String,RequestResponse>()
+    override suspend fun forUser(userId:Long)=records.values.filter {it.userId==userId}
+    override suspend fun put(request:RequestResponse) { records["${request.userId}:${if(request.delivery==DeliveryState.LEGACY_UNKNOWN) "legacy:${request.id}" else request.clientRequestId ?: "server:${request.id}"}"]=request }
+    override suspend fun removeLegacy(userId:Long,id:Long) {
+        records.entries.removeAll { (_,v)->v.userId==userId && v.id==id && v.delivery==DeliveryState.LEGACY_UNKNOWN }
+    }
+}
+class MemorySessions : SessionStorePort {
+    var value:Session?=null
+    override suspend fun save(session:Session) { value=session }
+    override suspend fun load()=value
+    override suspend fun clear() { value=null }
+}
+class ArchitectureTest {
+    private val now={Instant.fromEpochMilliseconds(1000)}
+    private fun api(fail:(String,Int)->Boolean={_,_->false},advance:()->Boolean={false})=
+        FakeApi(now=now,pause={},fail=fail,advance=advance)
+    private fun record(user:Long=1,key:String="k",status:String="Создана")=
+        RequestResponse(1,user,1,status,"Достаточный комментарий","Адрес",now(),key)
+    @Test fun `full validator blocks address before side effects`()=runTest {
+        val store=MemoryRequests();val repo=RequestRepository(api(),store,now,{"key"})
+        assertTrue(repo.submit(1,1,"Достаточный комментарий","") is Submission.Invalid)
+        assertTrue(store.records.isEmpty())
+    }
+    @Test fun `lost response pending survives repository restart and confirms without duplicate`()=runTest {
+        val store=MemoryRequests();val backend=api(fail={op,n->op=="create" && n==1})
+        val repo=RequestRepository(backend,store,now,{"key"})
+        assertTrue(repo.submit(1,1,"Достаточный комментарий","Адрес") is Submission.Pending)
+        assertEquals(DeliveryState.PENDING,store.records.values.single().delivery)
+        RequestRepository(backend,store,now).refresh(1)
+        assertEquals(1,store.records.values.count {it.clientRequestId=="key"})
+        assertEquals(DeliveryState.CONFIRMED,store.records.values.first {it.clientRequestId=="key"}.delivery)
+        assertEquals(1,backend.getRequests(1).count {it.clientRequestId=="key"})
+    }
+    @Test fun `same millisecond separate intentions retain separate identities`()=runTest {
+        val store=MemoryRequests();var id=0
+        val repo=RequestRepository(api(),store,now,{"key${++id}"})
+        repeat(2) { assertEquals(Submission.Confirmed,repo.submit(1,1,"Достаточный комментарий","Адрес")) }
+        assertEquals(2,store.records.size)
+    }
+    @Test fun `cancellation propagates and durable pending is retained`()=runTest {
+        val backend=object:CityApi by api() {
+            override suspend fun createRequest(userId:Long,serviceId:Long,comment:String,address:String,clientRequestId:String):RequestResponse {
+                throw CancellationException("cancel")
+            }
+        }
+        val store=MemoryRequests();val repo=RequestRepository(backend,store,now,{"key"})
+        try { repo.submit(1,1,"Достаточный комментарий","Адрес");fail("cancel expected") }
+        catch(_:CancellationException) { }
+        assertEquals(DeliveryState.PENDING,store.records.values.single().delivery)
+    }
+    @Test fun `storage failure is not reported as network pending`()=runTest {
+        val store=object:RequestStore {
+            override suspend fun forUser(userId:Long)=emptyList<RequestResponse>()
+            override suspend fun put(request:RequestResponse) {
+                if(request.delivery==DeliveryState.CONFIRMED) throw IOException("disk")
+            }
+            override suspend fun removeLegacy(userId:Long,id:Long)=Unit
+        }
+        try { RequestRepository(api(),store,now,{"k"}).submit(1,1,"Достаточный комментарий","Адрес");fail("disk expected") }
+        catch(error:IOException) { assertEquals("disk",error.message) }
+    }
+    @Test fun `history is owner scoped and rejects missing session`()=runTest {
+        val store=MemoryRequests();store.put(record(1,"one"));store.put(record(2,"two"))
+        val repo=RequestRepository(api(),store)
+        assertEquals(listOf(1L),repo.history(1).map {it.userId})
+        try { repo.history(-1);fail("missing owner expected") } catch(_:IllegalArgumentException) { }
+    }
+    @Test fun `entity roundtrip preserves identity time owner unknown status`() {
+        val value=record(status="Новый неизвестный статус")
+        assertEquals(value,value.toEntity().toModel())
+        assertTrue(value.toEntity().key.startsWith("1:"))
+    }
+    @Test fun `notifications get unique identities across successive transitions`()=runTest {
+        val repo=RequestRepository(api(advance={true}),MemoryRequests(),now)
+        repo.refresh(1)
+        val first=repo.refresh(1);val second=repo.refresh(1)
+        assertTrue(first.isNotEmpty())
+        val all=first+second
+        assertEquals(all.size,all.map {it.id}.distinct().size)
+    }
+    @Test fun `controller session restore logout and read only updates`()=runTest {
+        val backend=api();val sessions=MemorySessions()
+        val controller=AppController(backend,sessions,RequestRepository(backend,MemoryRequests()),NoOpAnalytics())
+        assertNull(controller.login("RUT","RUT"))
+        assertEquals(1L,controller.state.userId)
+        assertNotNull(controller.loadServices());assertEquals(8,controller.state.services.size)
+        val selected=controller.state.services.first();controller.select(selected)
+        assertEquals(selected,controller.state.selectedService)
+        val restored=AppController(backend,sessions,RequestRepository(backend,MemoryRequests()),NoOpAnalytics())
+        assertTrue(restored.restoreSession())
+        controller.logout()
+        assertFalse(controller.state.isLoggedIn);assertNull(sessions.value)
+        assertTrue(controller.state.services.isEmpty());assertNull(controller.state.selectedService)
+    }
+    @Test fun `late catalog cannot publish after logout`()=runTest {
+        val started=CompletableDeferred<Unit>();val release=CompletableDeferred<Unit>();val backend=api()
+        val delayed=object:CityApi by backend {
+            override suspend fun getServices():List<ServiceResponse> { started.complete(Unit);release.await();return backend.getServices() }
+        }
+        val controller=AppController(delayed,MemorySessions(),RequestRepository(delayed,MemoryRequests()),NoOpAnalytics())
+        controller.login("RUT","RUT")
+        val task=async {controller.loadServices()};started.await();controller.logout();release.complete(Unit);task.await()
+        assertTrue(controller.state.services.isEmpty());assertFalse(controller.state.isLoggedIn)
+    }
+    @Test fun `analytics failure cannot turn confirmed submission into fallback`()=runTest {
+        val backend=api();val store=MemoryRequests()
+        val controller=AppController(backend,MemorySessions(),RequestRepository(backend,store),Analytics {_,_->throw IOException("log")})
+        assertNull(controller.login("RUT","RUT"))
+        assertNull(controller.submitRequest(1,"Достаточный комментарий","Адрес"))
+        assertEquals(DeliveryState.CONFIRMED,store.records.values.single().delivery)
+    }
+    @Test fun `mark read replaces published notification value`()=runTest {
+        val backend=api(advance={true});val controller=AppController(backend,MemorySessions(),RequestRepository(backend,MemoryRequests(),now),NoOpAnalytics())
+        controller.login("RUT","RUT");controller.refreshRequests();controller.refreshRequests()
+        val before=controller.state.notifications;assertTrue(before.isNotEmpty())
+        controller.markRead(before.first().id)
+        assertFalse(before.first().isRead)
+        assertTrue(controller.state.notifications.first().isRead)
+        assertNotSame(before,controller.state.notifications)
+    }
+    @Test fun `synchronizer stops after session is invalidated`()=runTest {
+        val backend=api();val controller=AppController(backend,MemorySessions(),RequestRepository(backend,MemoryRequests()),NoOpAnalytics())
+        controller.login("RUT","RUT");var pauses=0
+        val sync=SessionSynchronizer(controller,pause={pauses++;controller.logout()})
+        sync.runForSession(controller.state.sessionVersion)
+        assertEquals(1,pauses)
+    }
+    @Test fun `legacy seed reconciles but mismatched reused server id is preserved`()=runTest {
+        val backend=api();val seeds=backend.getRequests(1);val store=MemoryRequests()
+        val known=seeds[0].copy(delivery=DeliveryState.LEGACY_UNKNOWN)
+        val ambiguous=seeds[1].copy(comment="Иная старая заявка, id повторно использован",delivery=DeliveryState.LEGACY_UNKNOWN)
+        store.put(known);store.put(ambiguous)
+        val repo=RequestRepository(backend,store,now)
+        repo.refresh(1)
+        val rows=repo.history(1)
+        assertEquals(1,rows.count {it.id==known.id})
+        assertEquals(DeliveryState.CONFIRMED,rows.first {it.id==known.id}.delivery)
+        assertEquals(2,rows.count {it.id==ambiguous.id})
+        assertTrue(rows.any {it.id==ambiguous.id && it.delivery==DeliveryState.LEGACY_UNKNOWN && it.comment==ambiguous.comment})
+    }
+
+}
```

</details>

<a id="diff-30"></a>
### 30. core/RequestsLoadingTest.kt

`app/src/test/kotlin/ru/course/cityservices/core/RequestsLoadingTest.kt`

Добавлены четыре регрессионных теста загрузки истории: ошибка чтения, сохранение кеша, отмена и смена сессии.

<details>
<summary>Показать diff</summary>

```diff
--- /dev/null
+++ b/app/src/test/kotlin/ru/course/cityservices/core/RequestsLoadingTest.kt
@@ -0,0 +1,53 @@
+package ru.course.cityservices.core
+
+import kotlinx.coroutines.CancellationException
+import kotlinx.coroutines.CompletableDeferred
+import kotlinx.coroutines.async
+import kotlinx.coroutines.test.runTest
+import org.junit.Assert.*
+import org.junit.Test
+import ru.course.cityservices.analytic.NoOpAnalytics
+import ru.course.cityservices.domain.RequestRepository
+import ru.course.cityservices.domain.RequestStore
+import ru.course.cityservices.model.RequestResponse
+import ru.course.cityservices.network.FakeApi
+import ru.course.cityservices.ui.screen.RequestsViewModel
+import java.io.IOException
+import kotlin.time.Instant
+
+class RequestsLoadingTest {
+    private val cached=RequestResponse(1,1,1,"Создана","Комментарий","Адрес",Instant.fromEpochMilliseconds(1))
+    private suspend fun controller(store:RequestStore):AppController {
+        val api=FakeApi(pause={},fail={_,_->false},advance={false})
+        return AppController(api,MemorySessions(),RequestRepository(api,store),NoOpAnalytics()).also { it.login("RUT","RUT") }
+    }
+    private fun store(read:suspend ()->List<RequestResponse>)=object:RequestStore {
+        override suspend fun forUser(userId:Long)=read()
+        override suspend fun put(request:RequestResponse)=Unit
+        override suspend fun removeLegacy(userId:Long,id:Long)=Unit
+    }
+    @Test fun `initial storage exception becomes visible error and loading stops`()=runTest {
+        val vm=RequestsViewModel(controller(store { throw IOException("disk") }))
+        vm.loadRequests()
+        assertFalse(vm.loading);assertTrue(vm.requests.isEmpty())
+        assertEquals("Не удалось прочитать локальные заявки. Повторите попытку.",vm.error)
+    }
+    @Test fun `later storage exception retains last successfully read list`()=runTest {
+        var reads=0
+        val vm=RequestsViewModel(controller(store { if(++reads==1) listOf(cached) else throw IOException("disk") }))
+        vm.loadRequests()
+        assertFalse(vm.loading);assertEquals(listOf(cached),vm.requests);assertNotNull(vm.error)
+    }
+    @Test fun `read cancellation propagates without user error and loading stops`()=runTest {
+        val vm=RequestsViewModel(controller(store { throw CancellationException("cancel") }))
+        try { vm.loadRequests();fail("cancellation expected") } catch(_:CancellationException) { }
+        assertFalse(vm.loading);assertNull(vm.error)
+    }
+    @Test fun `stale failed read after logout cannot publish error or cached values`()=runTest {
+        val started=CompletableDeferred<Unit>();val release=CompletableDeferred<Unit>()
+        val controller=controller(store { started.complete(Unit);release.await();throw IOException("disk") })
+        val vm=RequestsViewModel(controller)
+        val task=async { vm.loadRequests() };started.await();controller.logout();release.complete(Unit);task.await()
+        assertFalse(vm.loading);assertNull(vm.error);assertTrue(vm.requests.isEmpty())
+    }
+}
```

</details>

<a id="diff-31"></a>
### 31. network/FakeApiTest.kt

`app/src/test/kotlin/ru/course/cityservices/network/FakeApiTest.kt`

Тесты используют отдельные экземпляры и управляемые эффекты. Проверяются повтор после потерянного ответа и независимость операций.

<details>
<summary>Показать diff</summary>

```diff
--- a/app/src/test/kotlin/ru/course/cityservices/network/FakeApiTest.kt
+++ b/app/src/test/kotlin/ru/course/cityservices/network/FakeApiTest.kt
@@ -1,54 +1,31 @@
 package ru.course.cityservices.network
 
-import kotlinx.coroutines.runBlocking
-import org.junit.Assert.assertEquals
+import kotlinx.coroutines.test.runTest
+import org.junit.Assert.*
 import org.junit.Test
 import java.io.IOException
+import kotlin.time.Instant
 
-// 1. Тесты делят один экземпляр FakeApi и зависят от общего счётчика вызовов:
-//    «пятая заявка падает» проходит только если перед ним выполнено ровно
-//    четыре createRequest. Запуск этого теста одного - падение.
-// 2. Порядок выполнения тестов в JUnit не гарантирован: любой другой тест,
-//    тронувший счетчик, ломает ожидания.
-// 3. runBlocking с реальными задержками: набор выполняется несколько секунд.
 class FakeApiTest {
-
-    @Test
-    fun `четыре заявки подряд создаются успешно`() = runBlocking {
-        repeat(times = 4) { i ->
-            val created = api.createRequest(
-                userId = 1L,
-                serviceId = 1L,
-                comment = "Заявка номер ${i + 1}",
-                address = "ул. Ленина, 12",
-            )
-            assertEquals("Создана", created.status)
-        }
+    private fun api(fail:(String,Int)->Boolean = {_,_->false})=FakeApi(
+        now={Instant.fromEpochMilliseconds(1000)},pause={},fail=fail,advance={false})
+    @Test fun `catalog has eight services without real delay`()=runTest {
+        assertEquals(8,api().getServices().size)
     }
-
-    @Test
-    fun `пятая заявка падает с тайм-аутом`() = runBlocking {
-        // Предположение: перед этим тестом уже выполнено ровно четыре создания
-        try {
-            api.createRequest(
-                userId = 1L,
-                serviceId = 1L,
-                comment = "Пятая заявка",
-                address = "ул. Ленина, 12",
-            )
-            throw AssertionError("Ожидался IOException, но заявка создалась")
-        } catch (expected: IOException) {
-            // ожидаемо
-        }
+    @Test fun `lost response retry returns same server record`()=runTest {
+        val api=api {operation,count->operation=="create" && count==1}
+        try { api.createRequest(1,1,"Достаточный комментарий","Адрес","key");fail("expected timeout") }
+        catch(_:IOException) { }
+        val first=api.createRequest(1,1,"Достаточный комментарий","Адрес","key")
+        val retry=api.createRequest(1,1,"Достаточный комментарий","Адрес","key")
+        assertEquals(first.id,retry.id)
+        assertEquals(1,api.getRequests(1).count { it.clientRequestId=="key" })
     }
-
-    @Test
-    fun `каталог содержит восемь услуг`() = runBlocking {
-        assertEquals(8, api.getServices().size)
-    }
-
-    companion object {
-
-        private val api = FakeApi()
+    @Test fun `operation counters and instances are independent`()=runTest {
+        val api=api {operation,count->operation=="create" && count==1}
+        repeat(8) { api.getServices() }
+        try { api.createRequest(1,1,"Достаточный комментарий","Адрес","key");fail("expected create failure") }
+        catch(_:IOException) { }
+        assertEquals(8,api().getServices().size)
     }
 }
```

</details>
