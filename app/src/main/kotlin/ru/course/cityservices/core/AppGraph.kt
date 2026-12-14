package ru.course.cityservices.core

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import ru.course.cityservices.analytic.AnalyticsTracker
import ru.course.cityservices.domain.RequestRepository
import ru.course.cityservices.network.FakeApi
import ru.course.cityservices.storage.AppDatabase
import ru.course.cityservices.storage.RoomRequestStore
import ru.course.cityservices.storage.SessionStore

class AppGraph(context:Context) {
    private val database=Room.databaseBuilder(context.applicationContext,AppDatabase::class.java,"city-services.db")
        .addMigrations(object:Migration(1,2) {
            override fun migrate(db:SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS requests_new (`key` TEXT NOT NULL, id INTEGER NOT NULL, userId INTEGER NOT NULL, serviceId INTEGER NOT NULL, status TEXT NOT NULL, comment TEXT NOT NULL, address TEXT NOT NULL, createdAt INTEGER NOT NULL, clientRequestId TEXT, delivery TEXT NOT NULL, PRIMARY KEY(`key`))")
                db.execSQL("INSERT INTO requests_new SELECT userId || ':legacy:' || id, id,userId,serviceId,status,comment,address,createdAt,NULL,'LEGACY_UNKNOWN' FROM requests")
                db.execSQL("DROP TABLE requests")
                db.execSQL("ALTER TABLE requests_new RENAME TO requests")
            }
        }).build()
    private val api=FakeApi()
    val controller=AppController(api,SessionStore(context.applicationContext),RequestRepository(api,RoomRequestStore(database.requestDao())),AnalyticsTracker())
    val synchronizer=SessionSynchronizer(controller)
    fun close() { database.close() }
}
