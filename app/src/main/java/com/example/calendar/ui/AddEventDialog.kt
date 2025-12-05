package com.example.calendar.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.example.calendar.arch.CalendarViewModel
import com.example.calendar.database.entity.EventEntity
import com.example.calendar.databinding.AddEventDialogBinding
import com.example.calendar.util.Utils
import java.util.Calendar
import java.util.UUID

class AddEventDialog() {
    companion object {
        lateinit var dialogBinding: AddEventDialogBinding
        lateinit var viewModel: CalendarViewModel

        fun init(context: Context, viewModel: CalendarViewModel) {
            this.viewModel = viewModel
            dialogBinding = AddEventDialogBinding.inflate(LayoutInflater.from(context))
        }

        fun createDialog(context: Context): AlertDialog {

            val builder = AlertDialog.Builder(context)

            builder.setView(dialogBinding.root)
            val dialog = builder.create()
            return dialog
        }

        private fun hideKeyboardAndClearFocus(context: Context) {
            Utils.hideKeyboard(dialogBinding.root, context)
            dialogBinding.eventTitleEditText.clearFocus()
            dialogBinding.eventDescriptionEditText.clearFocus()
        }

        private fun cleanUI(formattedDate: String) {
            dialogBinding.eventTitleEditText.text = null
            dialogBinding.eventDescriptionEditText.text = null

            dialogBinding.dateEditText.setText(formattedDate)

            dialogBinding.startHourEditText.text = null
            dialogBinding.endHourEditText.text = null
        }

        fun createEvent(context: Context, dialog: AlertDialog, selectedDate: Long) {

            dialog.show()


            val formattedDate: String = Utils.formatLongDate(selectedDate)
            cleanUI(formattedDate)

            // region Listeners
            dialogBinding.root.setOnClickListener {
                hideKeyboardAndClearFocus(context)
            }

            // Permite alterar a data na criação do evento
            dialogBinding.dateTextField.setEndIconOnClickListener {
                hideKeyboardAndClearFocus(context)
                DatePickerDialog(
                    context,
                    Utils.datePicker(dialogBinding.dateEditText),
                    Utils.calendar.get(Calendar.YEAR),
                    Utils.calendar.get(Calendar.MONTH),
                    Utils.calendar.get(Calendar.DAY_OF_MONTH)
                ).show()
            }

            dialogBinding.startHourEditText.setOnClickListener {
                hideKeyboardAndClearFocus(context)
                TimePickerDialog(
                    context,
                    Utils.timePicker(dialogBinding.startHourEditText),
                    Utils.calendar.get(Calendar.HOUR_OF_DAY),
                    Utils.calendar.get(Calendar.MINUTE),
                    true
                ).show()
            }

            dialogBinding.endHourEditText.setOnClickListener {
                hideKeyboardAndClearFocus(context)
                TimePickerDialog(
                    context,
                    Utils.timePicker(dialogBinding.endHourEditText),
                    Utils.calendar.get(Calendar.HOUR_OF_DAY),
                    Utils.calendar.get(Calendar.MINUTE),
                    true
                ).show()
            }

            var validField: Boolean

            // region Save event
            dialogBinding.saveButton.setOnClickListener {

                validField = true

                dialogBinding.eventTitleTextField.error = null
                dialogBinding.startHourTextField.error = null
                dialogBinding.endHourTextField.error = null

                // Título obrigatório
                val eventTitle = dialogBinding.eventTitleEditText.text.toString().trim()
                if (eventTitle.isEmpty()) {
                    dialogBinding.eventTitleTextField.error = "Required field"
                    validField = false
                }

                val startHour = dialogBinding.startHourEditText.text.toString()
                val endHour = dialogBinding.endHourEditText.text.toString()

                // Hora de início obrigatória se houver hora de fim
                if (!endHour.isEmpty()) {
                    if (startHour.isEmpty()) {
                        Log.d("AddEventDialog", "Hora de início vazia")
                        dialogBinding.startHourTextField.error = "Required field"
                        validField = false
                    } else {
                        val startHourTimestamp = Utils.getTimeStampFromHour(startHour)
                        val endHourTimestamp = Utils.getTimeStampFromHour(endHour)

                        if (startHourTimestamp >= endHourTimestamp) {
                            dialogBinding.endHourTextField.error = "Invalid field"
                            AlertDialog.Builder(context)
                                .setTitle("⚠️ Hora inválida")
                                .setMessage("A hora de início deve ser anterior à hora de término.")
                                .setPositiveButton("Ok") { dialog, _ ->
                                    dialog.dismiss()
                                }
                                .create()
                                .show()
                            validField = false
                        }
                    }
                }

                if (!validField) {
                    return@setOnClickListener
                }

                val eventEntity = EventEntity(
                    id = UUID.randomUUID().toString(),
                    title = eventTitle,
                    description = dialogBinding.eventDescriptionEditText.text.toString().trim(),
                    date = Utils.eventDate,
                    startHour = startHour,
                    endHour = endHour
                )

                viewModel.insertEvent(eventEntity)

                Toast.makeText(context, "Evento adicionado com sucesso!", Toast.LENGTH_SHORT)
                    .show()
                dialog.dismiss()
                cleanUI(formattedDate)
            }
            // endregion

            dialogBinding.cancelButton.setOnClickListener {
                dialog.dismiss()
                cleanUI(formattedDate)
            }
        }
    }
}