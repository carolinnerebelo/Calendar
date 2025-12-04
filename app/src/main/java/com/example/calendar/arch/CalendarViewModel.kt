package com.example.calendar.arch

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.calendar.database.AppDatabase
import com.example.calendar.database.entity.EventEntity
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class CalendarViewModel: ViewModel() {
    private lateinit var repository: CalendarRepository

    private val _eventEntitiesLiveData = MutableLiveData<List<EventEntity>>()
    val eventEntitiesLiveData: LiveData<List<EventEntity>> = _eventEntitiesLiveData

    fun init(appDatabase: AppDatabase) {
        repository = CalendarRepository(appDatabase)

        viewModelScope.launch {
            repository.getAllEvents().collect { events ->
                _eventEntitiesLiveData.postValue(events)
            }

        }
    }

    fun insertEvent(eventEntity: EventEntity) {
        viewModelScope.launch {
            repository.insertEvent(eventEntity)
        }
    }

    fun deleteEvent(eventEntity: EventEntity) {
        viewModelScope.launch {
            repository.deleteEvent(eventEntity)
        }
    }

    fun updateEvent(eventEntity: EventEntity) {
        viewModelScope.launch {
            repository.updateEvent(eventEntity)
        }
    }
}