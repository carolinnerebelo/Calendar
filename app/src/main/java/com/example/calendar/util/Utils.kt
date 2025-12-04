package com.example.calendar.util

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.view.View
import android.view.inputmethod.InputMethodManager
import com.google.android.material.textfield.TextInputEditText
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class Utils {
    companion object {
        var eventDate = ""
        val calendar = Calendar.getInstance()
        private val longDateFormatter =
            SimpleDateFormat("dd 'de' MMMM 'de' yyyy", Locale.of("pt", "BR"))

        private val shortDateFormatter = SimpleDateFormat("dd/MM/yyyy", Locale.of("pt", "BR"))

        private val timeFormatter = SimpleDateFormat("HH:mm")


        // region Hour and Date formatters
        fun formatHour(timestamp: Long): String {
            return timeFormatter.format(timestamp)
        }

        fun formatShortDate(timestamp: Long): String {
            return shortDateFormatter.format(timestamp)
        }

        fun formatLongDate(timestamp: Long): String {
            return longDateFormatter.format(timestamp)
        }

        fun getTimeStampFromHour(hour: String): Long {
            val date: Date = timeFormatter.parse(hour)!!
            return date.time
        }

        fun getTimestampFromShortDate(shortDate: String): Long {
            val date: Date = shortDateFormatter.parse(shortDate)!!
            return date.time
        }

        // endregion

        // region DatePickerDialog and TimePickerDialog implementations
        fun timePicker(hourView: TextInputEditText) =
            TimePickerDialog.OnTimeSetListener { view, hourOfDay, minute ->
                calendar.apply {
                    set(Calendar.HOUR_OF_DAY, hourOfDay)
                    set(Calendar.MINUTE, minute)
                }
                hourView.setText(formatHour(calendar.timeInMillis))
            }

        fun datePicker(dateView: TextInputEditText) =
            DatePickerDialog.OnDateSetListener { view, year, month, dayOfMonth ->
                calendar.set(year, month, dayOfMonth)

                dateView.setText(formatLongDate(calendar.timeInMillis))
                eventDate = formatShortDate(calendar.timeInMillis)
            }

        fun hideKeyboard(view: View, context: Context) {
            val imm: InputMethodManager =
                context.applicationContext.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(view.windowToken, 0)
        }

        // endregion
    }
}