package com.ulpgc.proyectopamn.adapters.secondary.persistence.mock

import com.ulpgc.proyectopamn.domain.model.Chat
import com.ulpgc.proyectopamn.domain.model.ChatMessage
import com.ulpgc.proyectopamn.domain.ports.output.ChatOutputPort

/** Repositorio en memoria para chats y mensajes. */
class InMemoryChatRepository : ChatOutputPort {
    private val chats = mutableMapOf<String, Chat>()
    private val messages = mutableMapOf<String, MutableList<ChatMessage>>()

    override suspend fun getOrCreateChat(
        productId: String,
        productTitle: String,
        productImage: String?,
        sellerId: String,
        buyerId: String
    ): Chat {
        val chatId = "${productId}_${buyerId}"
        return chats.getOrPut(chatId) {
            Chat(
                id = chatId,
                productId = productId,
                productTitle = productTitle,
                productImage = productImage,
                sellerId = sellerId,
                buyerId = buyerId,
                lastMessage = "Conversación iniciada",
                lastMessageTimestamp = System.currentTimeMillis()
            )
        }
    }

    override suspend fun getBuyerChats(buyerId: String): List<Chat> =
        chats.values.filter { it.buyerId == buyerId }.sortedByDescending { it.lastMessageTimestamp }

    override suspend fun getSellerChats(sellerId: String): List<Chat> =
        chats.values.filter { it.sellerId == sellerId }.sortedByDescending { it.lastMessageTimestamp }

    override suspend fun getChatById(chatId: String): Chat? = chats[chatId]

    override suspend fun getMessages(chatId: String): List<ChatMessage> =
        messages[chatId]?.toList() ?: emptyList()

    override suspend fun sendMessage(chatId: String, senderId: String, text: String): ChatMessage {
        val msgList = messages.getOrPut(chatId) { mutableListOf() }
        val now = System.currentTimeMillis()
        val msg = ChatMessage(
            id = "msg_${now}_${msgList.size}",
            chatId = chatId,
            senderId = senderId,
            text = text,
            timestamp = now
        )
        msgList.add(msg)

        val existingChat = chats[chatId]
        if (existingChat != null) {
            chats[chatId] = existingChat.copy(
                lastMessage = text,
                lastMessageTimestamp = now
            )
        }
        return msg
    }
}
