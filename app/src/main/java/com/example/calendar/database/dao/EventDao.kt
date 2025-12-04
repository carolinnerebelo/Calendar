package com.example.calendar.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.calendar.database.entity.EventEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EventDao {

    @Query("SELECT * FROM event_entity")
    fun getAll(): Flow<List<EventEntity>>

    @Insert
    suspend fun insert(eventEntity: EventEntity)

    @Delete
    suspend fun delete(eventEntity: EventEntity)

    @Update
    suspend fun update(eventEntity: EventEntity)

}