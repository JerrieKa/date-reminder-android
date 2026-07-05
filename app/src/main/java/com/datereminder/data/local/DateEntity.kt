package com.datereminder.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dates")
data class DateEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val date: String,
    val type: String = "other",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
