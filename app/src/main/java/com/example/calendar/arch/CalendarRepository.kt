package com.example.calendar.arch

import com.example.calendar.database.AppDatabase
import com.example.calendar.database.entity.EventEntity
import kotlinx.coroutines.flow.Flow

class CalendarRepository(
    private val appDatabase: AppDatabase
) {

    suspend fun insertEvent(eventEntity: EventEntity) {
        appDatabase.eventDao().insert(eventEntity)
    }

    suspend fun deleteEvent(eventEntity: EventEntity) {
        appDatabase.eventDao().delete(eventEntity)
    }

    suspend fun updateEvent(eventEntity: EventEntity) {
        appDatabase.eventDao().update(eventEntity)
    }

    fun getAllEvents(): Flow<List<EventEntity>> {
        return appDatabase.eventDao().getAll()
    }

}