package com.ulpgc.proyectopamn.adapters.secondary.network.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.ulpgc.proyectopamn.domain.model.Chat
import com.ulpgc.proyectopamn.domain.model.ChatMessage
import com.ulpgc.proyectopamn.domain.ports.output.ChatOutputPort

/** Adaptador secundario de Firestore para gestionar chats y mensajes. */
class FirestoreChatAdapter(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
) : ChatOutputPort {

    override suspend fun getOrCreateChat(
        productId: String,
        productTitle: String,
        productImage: String?,
        sellerId: String,
        buyerId: String
    ): Chat {
        val chatId = "${productId}_${buyerId}"
        val chatRef = firestore.collection(CHATS).document(chatId)
        val doc = chatRef.get().awaitTask()
        if (doc.exists()) {
            return doc.toObject(ChatDocument::class.java)!!.toDomain()
        }

        val newChatDoc = ChatDocument(
            id = chatId,
            productId = productId,
            productTitle = productTitle,
            productImage = productImage ?: "",
            sellerId = sellerId,
            buyerId = buyerId,
            lastMessage = "Conversación iniciada",
            lastMessageTimestamp = System.currentTimeMillis()
        )
        chatRef.set(newChatDoc).awaitTask()
        return newChatDoc.toDomain()
    }

    override suspend fun getBuyerChats(buyerId: String): List<Chat> = try {
        firestore.collection(CHATS)
            .whereEqualTo("buyerId", buyerId)
            .get()
            .awaitTask()
            .documents
            .mapNotNull { it.toObject(ChatDocument::class.java)?.toDomain() }
            .sortedByDescending { it.lastMessageTimestamp }
    } catch (_: Exception) {
        emptyList()
    }

    override suspend fun getSellerChats(sellerId: String): List<Chat> = try {
        firestore.collection(CHATS)
            .whereEqualTo("sellerId", sellerId)
            .get()
            .awaitTask()
            .documents
            .mapNotNull { it.toObject(ChatDocument::class.java)?.toDomain() }
            .sortedByDescending { it.lastMessageTimestamp }
    } catch (_: Exception) {
        emptyList()
    }

    override suspend fun getChatById(chatId: String): Chat? = try {
        firestore.collection(CHATS).document(chatId).get().awaitTask()
            .toObject(ChatDocument::class.java)?.toDomain()
    } catch (_: Exception) {
        null
    }

    override suspend fun getMessages(chatId: String): List<ChatMessage> = try {
        firestore.collection(CHATS)
            .document(chatId)
            .collection(MESSAGES)
            .get()
            .awaitTask()
            .documents
            .mapNotNull { it.toObject(ChatMessageDocument::class.java)?.toDomain() }
            .sortedBy { it.timestamp }
    } catch (_: Exception) {
        emptyList()
    }

    override suspend fun sendMessage(chatId: String, senderId: String, text: String): ChatMessage {
        val msgRef = firestore.collection(CHATS).document(chatId).collection(MESSAGES).document()
        val now = System.currentTimeMillis()
        val msgDoc = ChatMessageDocument(
            id = msgRef.id,
            chatId = chatId,
            senderId = senderId,
            text = text,
            timestamp = now
        )
        msgRef.set(msgDoc).awaitTask()

        firestore.collection(CHATS).document(chatId).update(
            mapOf(
                "lastMessage" to text,
                "lastMessageTimestamp" to now
            )
        ).awaitTask()

        return msgDoc.toDomain()
    }

    private companion object {
        const val CHATS = "chats"
        const val MESSAGES = "messages"
    }
}

private data class ChatDocument(
    val id: String = "",
    val productId: String = "",
    val productTitle: String = "",
    val productImage: String = "",
    val sellerId: String = "",
    val buyerId: String = "",
    val lastMessage: String = "",
    val lastMessageTimestamp: Long = 0L,
) {
    fun toDomain() = Chat(
        id = id,
        productId = productId,
        productTitle = productTitle,
        productImage = productImage.ifBlank { null },
        sellerId = sellerId,
        buyerId = buyerId,
        lastMessage = lastMessage,
        lastMessageTimestamp = lastMessageTimestamp
    )
}

private data class ChatMessageDocument(
    val id: String = "",
    val chatId: String = "",
    val senderId: String = "",
    val text: String = "",
    val timestamp: Long = 0L,
) {
    fun toDomain() = ChatMessage(
        id = id,
        chatId = chatId,
        senderId = senderId,
        text = text,
        timestamp = timestamp
    )
}
