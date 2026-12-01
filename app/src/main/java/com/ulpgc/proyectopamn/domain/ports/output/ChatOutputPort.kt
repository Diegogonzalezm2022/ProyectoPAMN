package com.ulpgc.proyectopamn.domain.ports.output

import com.ulpgc.proyectopamn.domain.model.Chat
import com.ulpgc.proyectopamn.domain.model.ChatMessage

/**
 * Puerto de Salida: Gestión de persistencia y mensajes de chats.
 */
interface ChatOutputPort {
    suspend fun getOrCreateChat(
        productId: String,
        productTitle: String,
        productImage: String?,
        sellerId: String,
        buyerId: String
    ): Chat

    suspend fun getBuyerChats(buyerId: String): List<Chat>
    suspend fun getSellerChats(sellerId: String): List<Chat>
    suspend fun getChatById(chatId: String): Chat?
    suspend fun getMessages(chatId: String): List<ChatMessage>
    suspend fun sendMessage(chatId: String, senderId: String, text: String): ChatMessage
}
