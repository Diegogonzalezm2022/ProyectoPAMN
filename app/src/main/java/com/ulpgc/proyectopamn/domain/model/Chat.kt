package com.ulpgc.proyectopamn.domain.model

/**
 * Representa una conversación de chat sobre un producto específico entre un comprador y un vendedor.
 *
 * @param id Identificador único de la conversación (ej: `${productId}_${buyerId}`).
 * @param productId ID del producto sobre el que se conversa.
 * @param productTitle Título del producto.
 * @param productImage URL o URI de la imagen principal del producto.
 * @param sellerId ID del usuario vendedor del producto.
 * @param buyerId ID del usuario comprador interesado.
 * @param lastMessage Último mensaje enviado en la conversación.
 * @param lastMessageTimestamp Marca de tiempo (millis) del último mensaje.
 */
data class Chat(
    val id: String = "",
    val productId: String = "",
    val productTitle: String = "",
    val productImage: String? = null,
    val sellerId: String = "",
    val buyerId: String = "",
    val lastMessage: String = "",
    val lastMessageTimestamp: Long = 0L,
)
