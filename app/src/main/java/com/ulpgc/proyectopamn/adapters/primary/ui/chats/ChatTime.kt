package com.ulpgc.proyectopamn.adapters.primary.ui.chats

import java.text.DateFormat
import java.util.Calendar
import java.util.Date

/** Hora del mensaje: "10:30". */
fun formatMessageTime(timestamp: Long): String =
    DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(timestamp))

/** En la lista: la hora si es de hoy, la fecha si es de otro día. */
fun formatChatTime(timestamp: Long): String {
    val today = Calendar.getInstance()
    val day = Calendar.getInstance().apply { timeInMillis = timestamp }
    val isToday = today.get(Calendar.YEAR) == day.get(Calendar.YEAR) &&
        today.get(Calendar.DAY_OF_YEAR) == day.get(Calendar.DAY_OF_YEAR)
    return if (isToday) formatMessageTime(timestamp)
    else DateFormat.getDateInstance(DateFormat.SHORT).format(Date(timestamp))
}
