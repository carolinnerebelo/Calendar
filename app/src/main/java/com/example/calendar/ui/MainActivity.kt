package com.example.calendar.ui

import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.example.calendar.R
import com.example.calendar.arch.CalendarViewModel
import com.example.calendar.database.AppDatabase
import com.example.calendar.database.entity.EventEntity
import com.example.calendar.databinding.ActivityMainBinding
import com.example.calendar.util.SwipeToCheckCallback
import com.example.calendar.util.SwipeToDeleteCallback
import com.example.calendar.util.Utils
import java.util.Date

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val viewModel: CalendarViewModel by viewModels()
    private var selectedDate = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)

        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // limpar o db
        // lifecycleScope.launch(Dispatchers.Default) {  AppDatabase.clearDatabase() }

        viewModel.init(AppDatabase.getDatabase(this))
        AddEventDialog.init(this, viewModel)
        UpdateEventDialog.init(this, viewModel)

        // Adapter
        val eventEntityAdapter = EventEntityAdapter(this)
        binding.recyclerView.adapter = eventEntityAdapter

        handleSwipes()

        // region Calendar screen
        val initialDate = Date(binding.calendarView.date)
        Utils.calendar.time = initialDate

        selectDateAndUpdateUI(eventEntityAdapter)

        binding.calendarView.setOnDateChangeListener { view, year, month, dayOfMonth ->
            Utils.calendar.set(year, month, dayOfMonth)

            selectDateAndUpdateUI(eventEntityAdapter)
        }
        // endregion

        // region Add Event
        val dialog = AddEventDialog.createDialog(this)

        binding.fab.setOnClickListener {
            AddEventDialog.createEvent(this, dialog, Utils.getTimestampFromShortDate(selectedDate))
        }
        // endregion

    }

    private fun handleSwipes() {
        val swipeToDeleteHandler = object : SwipeToDeleteCallback(this) {
            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {

                val adapter = binding.recyclerView.adapter as EventEntityAdapter
                val position = viewHolder.bindingAdapterPosition
                val eventEntity = viewModel.eventEntitiesLiveData.value!![position]

                AlertDialog.Builder(this@MainActivity)
                    .setTitle("⚠️ Excluir evento")
                    .setMessage("Deseja realmente excluir o evento \"${eventEntity.title}\"?")
                    .setPositiveButton("Excluir") { dialog, which ->

                        viewModel.deleteEvent(eventEntity)
                        adapter.removeAt(viewHolder.bindingAdapterPosition)
                        adapter.notifyItemChanged(position)
                        dialog.dismiss()
                    }
                    .setNegativeButton("Cancelar") { dialog, which ->
                        adapter.notifyItemChanged(position)
                        dialog.dismiss()
                    }
                    .setCancelable(false)
                    .create()
                    .show()
            }
        }

        val swipeToCheckHandler = object : SwipeToCheckCallback(this) {
            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {

                val adapter = binding.recyclerView.adapter as EventEntityAdapter
                val position = viewHolder.bindingAdapterPosition
                val eventEntity = viewModel.eventEntitiesLiveData.value!![position]

                val isChecked = eventEntity.isChecked
                eventEntity.isChecked = !isChecked
                viewModel.updateEvent(eventEntity.copy(isChecked = eventEntity.isChecked))
                adapter.notifyItemChanged(position)
            }
        }

        var itemTouchHelper = ItemTouchHelper(swipeToDeleteHandler)
        itemTouchHelper.attachToRecyclerView(binding.recyclerView)

        itemTouchHelper = ItemTouchHelper(swipeToCheckHandler)
        itemTouchHelper.attachToRecyclerView(binding.recyclerView)
    }

    private fun selectDateAndUpdateUI(eventEntityAdapter: EventEntityAdapter) {
        selectedDate = Utils.formatShortDate(Utils.calendar.timeInMillis)
        Utils.eventDate = selectedDate

        binding.eventSectionTitleTextView.text =
            "Eventos de ${Utils.formatLongDate(Utils.calendar.timeInMillis)}"

        viewModel.eventEntitiesLiveData.observe(this) { eventEntityList ->
            val selectedEventList = eventEntityList.filter {
                it.date == selectedDate
            }
            eventEntityAdapter.updateData(selectedEventList as ArrayList<EventEntity>)
        }
    }
}

// PONTOS A MELHORAR
// o date picker nao tem a opção de digitar a data, sendo que no calendario do android tem isso
// (acho que não dá pra fazer isso usando o date picker