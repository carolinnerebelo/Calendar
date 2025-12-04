package com.example.calendar.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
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
        lateinit var context: Context
        lateinit var viewModel: CalendarViewModel

        fun init(context: Context, viewModel: CalendarViewModel) {
            this.context = context
            this.viewModel = viewModel
            dialogBinding = AddEventDialogBinding.inflate(LayoutInflater.from(Companion.context))
        }

        fun createDialog(): AlertDialog {

            val builder = AlertDialog.Builder(context)

            builder.setView(dialogBinding.root)
            val dialog = builder.create()
            return dialog
        }

        private fun hideKeyboardAndClearFocus() {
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

        fun createEvent(dialog: AlertDialog, selectedDate: Long) {

            dialog.show()


            val formattedDate: String = Utils.formatLongDate(selectedDate)
            cleanUI(formattedDate)

            // region Listeners
            dialogBinding.root.setOnClickListener {
                hideKeyboardAndClearFocus()
            }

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

            // region Save event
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

                val eventEntity = EventEntity(
                    id = UUID.randomUUID().toString(),
                    title = itemTitle,
                    description = dialogBinding.eventDescriptionEditText.text.toString().trim(),
                    date = Utils.eventDate,
                    startHour = startHour,
                    endHour = endHour
                )

                viewModel.insertEvent(eventEntity)

                Toast.makeText(context, "Evento adicionado com sucesso!", Toast.LENGTH_SHORT).show()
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