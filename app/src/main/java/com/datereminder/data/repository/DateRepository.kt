package com.datereminder.data.repository

import com.datereminder.data.local.AppDatabase
import com.datereminder.data.local.DateEntity
import com.datereminder.data.remote.DateRequest
import com.datereminder.data.remote.RetrofitClient
import com.datereminder.util.HashUtils
import kotlinx.coroutines.flow.Flow

class DateRepository(private val db: AppDatabase) {

    fun getDates(userId: String): Flow<List<DateEntity>> {
        return db.dateDao().getDatesByUser(userId)
    }

    suspend fun addDate(userId: String, title: String, date: String, type: String, notes: String): DateEntity {
        val id = HashUtils.generateId()
        val entity = DateEntity(
            id = id, userId = userId, title = title,
            date = date, type = type, notes = notes
        )
        db.dateDao().insert(entity)
        try {
            val api = RetrofitClient.getApi()
            api.addDate(DateRequest(title, date, type, notes))
        } catch (_: Exception) {}
        return entity
    }

    suspend fun updateDate(id: String, userId: String, title: String, date: String, type: String, notes: String) {
        db.dateDao().update(id, title, date, type, notes)
        try {
            val api = RetrofitClient.getApi()
            api.updateDate(id.toLong(), DateRequest(title, date, type, notes))
        } catch (_: Exception) {}
    }

    suspend fun deleteDate(id: String, userId: String) {
        db.dateDao().delete(id, userId)
        try {
            val api = RetrofitClient.getApi()
            api.deleteDate(id.toLong())
        } catch (_: Exception) {}
    }

    suspend fun refreshFromServer(userId: String) {
        try {
            val api = RetrofitClient.getApi()
            val remoteDates = api.getDates()
            db.dateDao().deleteAllForUser(userId)
            db.dateDao().insertAll(remoteDates.map {
                DateEntity(
                    id = it.id.toString(), userId = userId,
                    title = it.title, date = it.date,
                    type = it.type, notes = it.notes
                )
            })
        } catch (_: Exception) {}
    }
}
