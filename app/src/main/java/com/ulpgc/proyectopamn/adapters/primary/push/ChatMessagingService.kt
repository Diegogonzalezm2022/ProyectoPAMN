package com.ulpgc.proyectopamn.adapters.primary.push

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.ulpgc.proyectopamn.config.AppDependencyContainer
import com.ulpgc.proyectopamn.domain.model.IncomingMessage
import com.ulpgc.proyectopamn.domain.model.MessageType
import kotlinx.coroutines.runBlocking

/**
 * Adaptador primario: Android lo despierta cuando llega un push, aunque la app esté cerrada.
 * No decide nada: traduce el push a [IncomingMessage] y se lo da al caso de uso.
 */
class ChatMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        val message = remoteMessage.data.toIncomingMessage() ?: return
        AppDependencyContainer.getReceiveIncomingMessageInputPort(this).receive(message)
    }

    override fun onNewToken(token: String) {
        // Android llama a esto en un hilo aparte, así que esperar aquí no congela la pantalla.
        runBlocking {
            AppDependencyContainer.getRegisterDeviceInputPort(this@ChatMessagingService)
                .onTokenRefreshed(token)
        }
    }
}

/** Los datos los manda la Cloud Function `notifyNewChatMessage` (todo llega como texto). */
private fun Map<String, String>.toIncomingMessage(): IncomingMessage? {
    val chatId = this["chatId"]?.takeIf { it.isNotBlank() } ?: return null
    return IncomingMessage(
        chatId = chatId,
        senderName = this["senderName"].orEmpty(),
        productTitle = this["productTitle"].orEmpty(),
        type = MessageType.entries.find { it.name == this["type"] } ?: MessageType.TEXT,
        text = this["text"].orEmpty(),
        offerPriceInCents = this["offerPrice"]?.toLongOrNull(),
    )
}
