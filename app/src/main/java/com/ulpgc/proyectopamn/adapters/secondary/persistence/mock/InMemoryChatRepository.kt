package com.ulpgc.proyectopamn.adapters.secondary.persistence.mock

import com.ulpgc.proyectopamn.domain.model.Chat
import com.ulpgc.proyectopamn.domain.model.ChatError
import com.ulpgc.proyectopamn.domain.model.ChatMessage
import com.ulpgc.proyectopamn.domain.model.ChatStatus
import com.ulpgc.proyectopamn.domain.model.OfferStatus
import com.ulpgc.proyectopamn.domain.ports.output.ChatOutputPort
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.update

/** Repositorio en memoria para chats y mensajes. Los [MutableStateFlow] avisan de cada cambio. */
class InMemoryChatRepository : ChatOutputPort {
    private val chats = MutableStateFlow<Map<String, Chat>>(emptyMap())
    private val messages = MutableStateFlow<Map<String, List<ChatMessage>>>(emptyMap())
    private var nextId = 1

    override suspend fun getOrCreateChat(
        productId: String,
        productTitle: String,
        productImage: String?,
        sellerId: String,
        buyerId: String
    ): Chat {
        val chatId = "${productId}_${buyerId}"
        chats.value[chatId]?.let { return it }
        val chat = Chat(
            id = chatId,
            productId = productId,
            productTitle = productTitle,
            productImage = productImage,
            sellerId = sellerId,
            buyerId = buyerId,
        )
        chats.update { it + (chatId to chat) }
        return chat
    }

    override suspend fun getChatById(chatId: String): Chat? = chats.value[chatId]

    override fun observeChat(chatId: String): Flow<Chat> = chats.mapNotNull { it[chatId] }

    override fun observeBuyerChats(buyerId: String): Flow<List<Chat>> = observeChats { it.buyerId == buyerId }

    override fun observeSellerChats(sellerId: String): Flow<List<Chat>> = observeChats { it.sellerId == sellerId }

    private fun observeChats(filter: (Chat) -> Boolean): Flow<List<Chat>> =
        chats.map { all -> all.values.filter(filter).sortedByDescending { it.lastMessageTimestamp } }

    override fun observeMessages(chatId: String): Flow<List<ChatMessage>> =
        messages.map { it[chatId].orEmpty() }

    override suspend fun sendMessage(message: ChatMessage) {
        val saved = message.copy(id = "msg_${nextId++}", timestamp = System.currentTimeMillis())
        messages.update { it + (saved.chatId to it[saved.chatId].orEmpty() + saved) }
        val chat = chats.value[saved.chatId] ?: return
        val updated = chat.copy(
            lastMessage = saved.text,
            lastMessageType = saved.type,
            lastMessageTimestamp = saved.timestamp,
            lastSenderId = saved.senderId,
        )
        chats.update { it + (chat.id to updated) }
    }

    override suspend fun answerOffer(chatId: String, messageId: String, status: OfferStatus) {
        val offer = messages.value[chatId].orEmpty().find { it.id == messageId }?.offer
        if (offer?.status != OfferStatus.PENDING) throw ChatError.OfferClosed
        messages.update { all ->
            val changed = all[chatId].orEmpty().map {
                if (it.id == messageId) it.copy(offer = offer.copy(status = status)) else it
            }
            all + (chatId to changed)
        }
    }

    override suspend fun setPendingSale(chatId: String, offerMessageId: String?) {
        chats.update { all -> all[chatId]?.let { all + (chatId to it.copy(pendingSaleOfferId = offerMessageId)) } ?: all }
    }

    override suspend fun findChatsOfProduct(productId: String): List<Chat> =
        chats.value.values.filter { it.productId == productId }

    override suspend fun updateStatuses(changes: Map<String, ChatStatus>) {
        chats.update { all ->
            all + changes.mapNotNull { (id, status) -> all[id]?.let { id to it.copy(status = status) } }
        }
    }
}
