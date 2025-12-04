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
        lateinit var context: Context
        lateinit var viewModel: CalendarViewModel

        //
        fun init(context: Context, viewModel: CalendarViewModel) {
            this.context = context
            this.viewModel = viewModel
            dialogBinding = UpdateEventDialogBinding.inflate(LayoutInflater.from(Companion.context))
        }

        fun createDialog(): AlertDialog {

            val builder = AlertDialog.Builder(context)

            // unico jeito pra resolver o problema relacionado aos view holders foi inflando o layout toda vez
            dialogBinding = UpdateEventDialogBinding.inflate(LayoutInflater.from(context))

            builder.setView(dialogBinding.root)
            val dialog = builder.create()
            return dialog
        }

        fun updateEvent(dialog: AlertDialog, eventEntity: EventEntity) {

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
                hideKeyboardAndClearFocus()
                DatePickerDialog(
                    context,
                    Utils.datePicker(dialogBinding.dateEditText),
                    Utils.calendar.get(Calendar.YEAR),
                    Utils.calendar.get(Calendar.MONTH),
                    Utils.calendar.get(Calendar.DAY_OF_MONTH)
                ).show()
            }

            dialogBinding.startHourEditText.setOnClickListener {
                hideKeyboardAndClearFocus()
                TimePickerDialog(
                    context,
                    Utils.timePicker(dialogBinding.startHourEditText),
                    Utils.calendar.get(Calendar.HOUR_OF_DAY),
                    Utils.calendar.get(Calendar.MINUTE),
                    true
                ).show()
            }

            dialogBinding.endHourEditText.setOnClickListener {
                hideKeyboardAndClearFocus()
                TimePickerDialog(
                    context,
                    Utils.timePicker(dialogBinding.endHourEditText),
                    Utils.calendar.get(Calendar.HOUR_OF_DAY),
                    Utils.calendar.get(Calendar.MINUTE),
                    true
                ).show()
            }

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

                // Título obrigatório
                val itemTitle = dialogBinding.eventTitleEditText.text.toString().trim()
                if (itemTitle.isEmpty()) {
                    dialogBinding.eventTitleTextField.error = "Required field"
                    return@setOnClickListener
                }
                dialogBinding.eventTitleTextField.error = null

                val startHour = dialogBinding.startHourEditText.text.toString()
                val endHour = dialogBinding.endHourEditText.text.toString()

                // Hora de início obrigatória se houver hora de fim
                if (!endHour.isEmpty()) {
                    if (startHour.isEmpty()) {
                        dialogBinding.startHourEditText.error = "Required field"
                        return@setOnClickListener
                    }

                    // Hora de início deve ser menor que a de fim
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

                        return@setOnClickListener
                    }
                }

                dialogBinding.startHourEditText.error = null
                dialogBinding.endHourEditText.error = null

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

        private fun hideKeyboardAndClearFocus() {
            Utils.hideKeyboard(dialogBinding.root, context)
            dialogBinding.eventTitleEditText.clearFocus()
            dialogBinding.eventDescriptionEditText.clearFocus()
        }
    }
}