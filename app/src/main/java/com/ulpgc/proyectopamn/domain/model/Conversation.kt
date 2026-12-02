package com.ulpgc.proyectopamn.domain.model

/**
 * Todo lo que hace falta para enseñar una conversación.
 *
 * @param currentUserId quién está mirando (para saber qué mensajes son suyos).
 * @param otherUser la otra persona; `null` si no se ha podido cargar o borró su cuenta.
 */
data class Conversation(
    val chat: Chat,
    val currentUserId: String,
    val otherUser: UserProfile?,
    val messages: List<ChatMessage>,
) {
    val isSeller: Boolean get() = currentUserId == chat.sellerId
}
