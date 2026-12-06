package com.ulpgc.proyectopamn.adapters.secondary.device

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.ulpgc.proyectopamn.R
import com.ulpgc.proyectopamn.domain.model.IncomingMessage
import com.ulpgc.proyectopamn.domain.model.MessageType
import com.ulpgc.proyectopamn.domain.ports.output.MessageNotificationOutputPort
import java.text.NumberFormat
import java.util.Locale

/**
 * Enseña los mensajes nuevos en la barra de notificaciones de Android.
 * Al pulsar el aviso se abre la app en ese chat ([EXTRA_CHAT_ID]).
 */
class AndroidMessageNotificationAdapter(context: Context) : MessageNotificationOutputPort {

    private val context = context.applicationContext
    private val manager = NotificationManagerCompat.from(this.context)

    init {
        createChannel()
    }

    override fun showNewMessage(message: IncomingMessage) {
        if (!canNotify()) return
        val body = bodyOf(message)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_chat)
            .setContentTitle(message.senderName.ifBlank { context.getString(R.string.chat_unknown_user) })
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setSubText(message.productTitle.ifBlank { null })
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openChatIntent(message.chatId))
            .build()
        try {
            // Un aviso por chat: si llegan varios mensajes, se actualiza en vez de amontonarse.
            manager.notify(message.chatId.hashCode(), notification)
        } catch (_: SecurityException) {
            // El usuario quitó el permiso justo ahora: no hay nada que hacer.
        }
    }

    override fun dismiss(chatId: String) {
        manager.cancel(chatId.hashCode())
    }

    /** Desde Android 13 hace falta el permiso; antes basta con que no estén desactivadas. */
    private fun canNotify(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) return false
        return manager.areNotificationsEnabled()
    }

    private fun bodyOf(message: IncomingMessage): String = when (message.type) {
        MessageType.TEXT -> message.text
        MessageType.PHOTO -> context.getString(R.string.notification_photo)
        MessageType.OFFER -> context.getString(
            R.string.notification_offer,
            formatPrice(message.offerPriceInCents ?: 0L),
        )
    }

    private fun formatPrice(priceInCents: Long): String =
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-ES")).format(priceInCents / 100.0)

    /** Abre la app (o la trae al frente si ya estaba abierta) en el chat del aviso. */
    private fun openChatIntent(chatId: String): PendingIntent? {
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
            ?.putExtra(EXTRA_CHAT_ID, chatId)
            ?.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            ?: return null
        // Un código distinto por chat: si no, Android reutiliza el primero y abriría otro chat.
        return PendingIntent.getActivity(
            context,
            chatId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    /** Canal propio: el usuario puede silenciar los mensajes desde Ajustes sin tocar el resto. */
    private fun createChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = context.getString(R.string.notification_channel_description)
        }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    companion object {
        const val EXTRA_CHAT_ID = "com.ulpgc.proyectopamn.CHAT_ID"
        private const val CHANNEL_ID = "chat_messages"
    }
}
