package com.ulpgc.proyectopamn.domain.model

/**
 * Representa un mensaje individual dentro de una conversación de chat.
 *
 * @param id Identificador único del mensaje.
 * @param chatId ID del chat al que pertenece.
 * @param senderId ID del usuario emisor del mensaje.
 * @param text Contenido textual del mensaje.
 * @param timestamp Marca de tiempo (millis) del envío.
 */
data class ChatMessage(
    val id: String = "",
    val chatId: String = "",
    val senderId: String = "",
    val text: String = "",
    val timestamp: Long = 0L,
)
