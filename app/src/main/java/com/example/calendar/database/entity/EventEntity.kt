package com.example.calendar.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "event_entity")
data class EventEntity(
    @PrimaryKey
    val id: String = "",
    val title: String = "",
    val description: String? = null,
    val date: String = "",
    val startHour: String = "",
    val endHour: String = "",
    var isChecked: Boolean = false
) {
    override fun toString(): String {
        return "Event: $title: Description: $description, Date: $date, Start Hour: $startHour, End Hour: $endHour"
    }
}

// da pra usar Date e Calendar juntos
//     val date = Date()
//    val cal = Calendar.getInstance()
//    cal.time = date
//    cal.add(Calendar.MONTH, 1)
//    val datePlusOneMonth: Date = cal.time

