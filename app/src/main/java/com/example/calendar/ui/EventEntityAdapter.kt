package com.example.calendar.ui

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.AppCompatTextView
import androidx.recyclerview.widget.RecyclerView
import com.example.calendar.R
import com.example.calendar.database.entity.EventEntity
import com.google.android.material.card.MaterialCardView

class EventEntityAdapter(val context: Context) :
    RecyclerView.Adapter<EventEntityAdapter.EventEntityViewHolder>() {
    private var dataSet = ArrayList<EventEntity>()

    fun getEvent(position: Int): EventEntity {
        return dataSet[position]
    }

    inner class EventEntityViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val eventTitleTextView: AppCompatTextView = view.findViewById(R.id.eventTitleTextView)
        val eventHoursTextView: AppCompatTextView = view.findViewById(R.id.eventHoursTextView)
        val eventDescriptionTextView: AppCompatTextView = view.findViewById(R.id.eventDescriptionTextView)
        val eventCardView: MaterialCardView = view.findViewById(R.id.eventCardView)
        val coloredBar: AppCompatTextView = view.findViewById(R.id.coloredBar)

        val dialog by lazy {
            UpdateEventDialog.createDialog(context)
        }

        fun bind(eventEntity: EventEntity) {

            val hourField = if (eventEntity.startHour.isEmpty()) ""
                            else if (eventEntity.endHour.isEmpty()) eventEntity.startHour
                            else "${eventEntity.startHour} - ${eventEntity.endHour}"

            eventTitleTextView.text = eventEntity.title
            eventHoursTextView.text = hourField
            eventDescriptionTextView.text = eventEntity.description

            eventCardView.setOnClickListener {
                UpdateEventDialog.updateEvent(context, dialog, eventEntity)
            }

            if (eventEntity.isChecked) {
                eventTitleTextView.paintFlags = Paint.STRIKE_THRU_TEXT_FLAG
                coloredBar.setBackgroundColor(Color.parseColor("#A1C300"))
            } else {
                eventTitleTextView.paintFlags = 0
                coloredBar.setBackgroundColor(Color.parseColor("#1398F8"))
            }

        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): EventEntityViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.view_holder_event_entity, parent, false)

        return EventEntityViewHolder(view)
    }

    override fun onBindViewHolder(
        viewHolder: EventEntityViewHolder,
        position: Int
    ) {
        viewHolder.bind(dataSet[position])
    }

    override fun getItemCount(): Int {
        return dataSet.size
    }

    fun updateData(newItems: ArrayList<EventEntity>) {
        dataSet = newItems
        notifyDataSetChanged()
    }

    fun removeAt(position: Int) {
        dataSet.removeAt(position)
        notifyItemRemoved(position)
    }
}