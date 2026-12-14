package ru.course.cityservices.storage

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface RequestDao {
    @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun insert(request: RequestEntity)
    @Query("SELECT * FROM requests WHERE userId = :userId ORDER BY createdAt DESC")
    suspend fun forUser(userId: Long): List<RequestEntity>
    @Query("DELETE FROM requests WHERE userId = :userId AND id = :id AND delivery = 'LEGACY_UNKNOWN'")
    suspend fun removeLegacy(userId: Long, id: Long)
}
