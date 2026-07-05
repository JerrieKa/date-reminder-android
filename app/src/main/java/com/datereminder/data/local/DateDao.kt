package com.datereminder.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DateDao {

    @Query("SELECT * FROM dates WHERE userId = :userId ORDER BY date ASC")
    fun getDatesByUser(userId: String): Flow<List<DateEntity>>

    @Query("SELECT * FROM dates WHERE userId = :userId ORDER BY date ASC")
    suspend fun getDatesByUserList(userId: String): List<DateEntity>

    @Query("SELECT * FROM dates WHERE id = :id LIMIT 1")
    suspend fun getDateById(id: String): DateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(date: DateEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(dates: List<DateEntity>)

    @Query("UPDATE dates SET title = :title, date = :date, type = :type, notes = :notes WHERE id = :id")
    suspend fun update(id: String, title: String, date: String, type: String, notes: String)

    @Query("DELETE FROM dates WHERE id = :id AND userId = :userId")
    suspend fun delete(id: String, userId: String)

    @Query("DELETE FROM dates WHERE userId = :userId")
    suspend fun deleteAllForUser(userId: String)
}
