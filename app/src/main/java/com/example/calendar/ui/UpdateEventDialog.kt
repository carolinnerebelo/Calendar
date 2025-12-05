package com.example.calendar.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.example.calendar.arch.CalendarViewModel
import com.example.calendar.database.entity.EventEntity
import com.example.calendar.databinding.UpdateEventDialogBinding
import com.example.calendar.util.Utils
import java.util.Calendar

class UpdateEventDialog() {

    companion object {
        lateinit var dialogBinding: UpdateEventDialogBinding
        lateinit var viewModel: CalendarViewModel

        fun init(context: Context, viewModel: CalendarViewModel) {
            this.viewModel = viewModel
            dialogBinding = UpdateEventDialogBinding.inflate(LayoutInflater.from(context))
        }

        fun createDialog(context: Context): AlertDialog {

            val builder = AlertDialog.Builder(context)

            // unico jeito pra resolver o problema relacionado aos view holders foi inflando o layout toda vez
            dialogBinding = UpdateEventDialogBinding.inflate(LayoutInflater.from(context))

            builder.setView(dialogBinding.root)
            val dialog = builder.create()
            return dialog
        }

        fun updateEvent(context: Context, dialog: AlertDialog, eventEntity: EventEntity) {

            dialog.show()

            // Alterando o dialog
            dialogBinding.deleteButton.visibility = View.VISIBLE
            dialogBinding.dialogTitleTextView.text = "Atualizar evento"
            dialogBinding.saveButton.text = "Atualizar"

            // Colocando as informações do evento existente na tela
            dialogBinding.eventTitleEditText.setText(eventEntity.title)
            dialogBinding.eventDescriptionEditText.setText(eventEntity.description)

            val timestamp = Utils.getTimestampFromShortDate(eventEntity.date)
            val eventDate = Utils.formatLongDate(timestamp)

            dialogBinding.dateEditText.setText(eventDate)
            dialogBinding.startHourEditText.setText(eventEntity.startHour)
            dialogBinding.endHourEditText.setText(eventEntity.endHour)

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

            dialogBinding.deleteButton.setOnClickListener {

                AlertDialog.Builder(context)
                    .setTitle("⚠️ Excluir evento")
                    .setMessage("Deseja realmente excluir o evento \"${eventEntity.title}\"?")
                    .setPositiveButton("Excluir") { dialog, _ ->

                        viewModel.deleteEvent(eventEntity)
                        dialog.dismiss()
                    }
                    .setNegativeButton("Cancelar") { dialog, _ ->
                        dialog.dismiss()
                    }
                    .create()
                    .show()

                dialog.dismiss()
            }

            dialogBinding.saveButton.setOnClickListener {

                validField = true

                dialogBinding.eventTitleTextField.error = null
                dialogBinding.startHourTextField.error = null
                dialogBinding.endHourTextField.error = null

                // Título obrigatório
                val eventTitle =
                    dialogBinding.eventTitleEditText.text.toString().trim()
                if (eventTitle.isEmpty()) {
                    dialogBinding.eventTitleTextField.error =
                        "Required field"
                    validField = false
                }

                val startHour =
                    dialogBinding.startHourEditText.text.toString()
                val endHour = dialogBinding.endHourEditText.text.toString()

                // Hora de início obrigatória se houver hora de fim
                if (!endHour.isEmpty()) {
                    if (startHour.isEmpty()) {
                        Log.d("AddEventDialog", "Hora de início vazia")
                        dialogBinding.startHourTextField.error =
                            "Required field"
                        validField = false
                    } else {
                        val startHourTimestamp = Utils.getTimeStampFromHour(startHour)
                        val endHourTimestamp = Utils.getTimeStampFromHour(endHour)

                        if (startHourTimestamp >= endHourTimestamp) {
                            dialogBinding.endHourTextField.error =
                                "Invalid field"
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

                val updatedEventEntity = eventEntity.copy(
                    title = dialogBinding.eventTitleEditText.text.toString().trim(),
                    description = dialogBinding.eventDescriptionEditText.text.toString().trim(),
                    date = Utils.eventDate,
                    startHour = dialogBinding.startHourEditText.text.toString(),
                    endHour = dialogBinding.endHourEditText.text.toString()
                )

                viewModel.updateEvent(updatedEventEntity)
                Toast.makeText(
                    context,
                    "Evento atualizado com sucesso!",
                    Toast.LENGTH_SHORT
                ).show()

                dialog.dismiss()
            }

            dialogBinding.cancelButton.setOnClickListener {
                dialog.dismiss()
            }
        }

        private fun hideKeyboardAndClearFocus(context: Context) {
            Utils.hideKeyboard(dialogBinding.root, context)
            dialogBinding.eventTitleEditText.clearFocus()
            dialogBinding.eventDescriptionEditText.clearFocus()
        }
    }
}