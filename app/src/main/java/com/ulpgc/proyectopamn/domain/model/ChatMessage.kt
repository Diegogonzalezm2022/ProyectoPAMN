package com.ulpgc.proyectopamn.domain.model

/**
 * Representa un mensaje individual dentro de una conversación de chat.
 *
 * Un mensaje es texto, una foto ([imageUrl]) o una oferta de precio ([offer]).
 *
 * @param id Identificador único del mensaje.
 * @param chatId ID del chat al que pertenece.
 * @param senderId ID del usuario emisor del mensaje.
 * @param text Contenido textual del mensaje.
 * @param timestamp Marca de tiempo (millis) del envío.
 * @param isPending `true` mientras el mensaje no ha llegado todavía a la nube.
 */
data class ChatMessage(
    val id: String = "",
    val chatId: String = "",
    val senderId: String = "",
    val text: String = "",
    val imageUrl: String? = null,
    val offer: PriceOffer? = null,
    val timestamp: Long = 0L,
    val isPending: Boolean = false,
) {
    val type: MessageType
        get() = when {
            offer != null -> MessageType.OFFER
            imageUrl != null -> MessageType.PHOTO
            else -> MessageType.TEXT
        }
}

enum class MessageType { TEXT, PHOTO, OFFER }
