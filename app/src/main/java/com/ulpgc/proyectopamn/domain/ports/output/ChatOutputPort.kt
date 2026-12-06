package com.ulpgc.proyectopamn.domain.ports.output

import com.ulpgc.proyectopamn.domain.model.Chat
import com.ulpgc.proyectopamn.domain.model.ChatMessage
import com.ulpgc.proyectopamn.domain.model.ChatStatus
import com.ulpgc.proyectopamn.domain.model.OfferStatus
import kotlinx.coroutines.flow.Flow

/**
 * Puerto de Salida: Gestión de persistencia y mensajes de chats.
 *
 * Los `observe...` devuelven un [Flow]: emiten la lista actual y otra vez cada vez que cambia.
 * Si algo falla, las funciones lanzan la excepción (y los Flow terminan con ella):
 * "no hay mensajes" y "no se han podido cargar" son cosas distintas.
 */
interface ChatOutputPort {
    suspend fun getOrCreateChat(
        productId: String,
        productTitle: String,
        productImage: String?,
        sellerId: String,
        buyerId: String
    ): Chat

    suspend fun getChatById(chatId: String): Chat?
    /** El chat en tiempo real: emite otra vez cada vez que cambia (estado, venta pendiente...). */
    fun observeChat(chatId: String): Flow<Chat>

    /** Del más reciente al más antiguo. */
    fun observeBuyerChats(buyerId: String): Flow<List<Chat>>
    fun observeSellerChats(sellerId: String): Flow<List<Chat>>

    /** Del más antiguo al más reciente. */
    fun observeMessages(chatId: String): Flow<List<ChatMessage>>

    /** Guarda el mensaje (y sube su foto, si lleva una). El id y la hora los pone el adaptador. */
    suspend fun sendMessage(message: ChatMessage)

    /** Cambia el estado de una oferta **pendiente**. Si ya estaba contestada, lanza `ChatError.OfferClosed`. */
    suspend fun answerOffer(chatId: String, messageId: String, status: OfferStatus)
    /** Apunta (o borra, con `null`) la oferta aceptada que el vendedor tiene que confirmar. */
    suspend fun setPendingSale(chatId: String, offerMessageId: String?)
    /** Todos los chats de un producto (de todos los compradores). */
    suspend fun findChatsOfProduct(productId: String): List<Chat>
    /** Cambia el estado de varios chats a la vez: o cambian todos o ninguno. */
    suspend fun updateStatuses(changes: Map<String, ChatStatus>)
}
