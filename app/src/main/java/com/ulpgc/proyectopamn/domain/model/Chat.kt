package com.ulpgc.proyectopamn.domain.model

/**
 * Representa una conversación de chat sobre un producto específico entre un comprador y un vendedor.
 *
 * @param id Identificador único de la conversación (`productId_buyerId`).
 * @param productId ID del producto sobre el que se conversa.
 * @param productTitle Título del producto.
 * @param productImage URL o URI de la imagen principal del producto.
 * @param sellerId ID del usuario vendedor del producto.
 * @param buyerId ID del usuario comprador interesado.
 * @param lastMessage Texto del último mensaje (vacío si fue una foto o una oferta).
 * @param lastMessageType Tipo del último mensaje: la pantalla decide qué texto enseñar.
 * @param lastMessageTimestamp Marca de tiempo (millis) del último mensaje. 0 si aún no hay ninguno.
 * @param lastSenderId ID del emisor del último mensaje.
 * @param status En qué punto está la conversación (abierta, venta en curso, cerrada...).
 * @param pendingSaleOfferId Oferta que el comprador aceptó y que el vendedor aún no ha confirmado.
 */
data class Chat(
    val id: String = "",
    val productId: String = "",
    val productTitle: String = "",
    val productImage: String? = null,
    val sellerId: String = "",
    val buyerId: String = "",
    val lastMessage: String = "",
    val lastMessageType: MessageType = MessageType.TEXT,
    val lastMessageTimestamp: Long = 0L,
    val lastSenderId: String = "",
    val status: ChatStatus = ChatStatus.OPEN,
    val pendingSaleOfferId: String? = null,
) {
    val hasMessages: Boolean get() = lastMessageTimestamp > 0L

    /** Se aceptó una oferta y el vendedor tiene que decidir si quita el producto de la venta. */
    val isAwaitingSaleDecision: Boolean get() = pendingSaleOfferId != null && status == ChatStatus.OPEN

    fun isParticipant(userId: String): Boolean = userId == buyerId || userId == sellerId

    /** Id de la persona con la que habla [userId]. */
    fun otherParticipantId(userId: String): String = if (userId == buyerId) sellerId else buyerId
}
