package ru.course.cityservices.storage

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities=[RequestEntity::class],version=2,exportSchema=false)
abstract class AppDatabase : RoomDatabase() { abstract fun requestDao(): RequestDao }
