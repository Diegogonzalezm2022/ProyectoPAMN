package com.ulpgc.proyectopamn.adapters.secondary.network.firebase

import android.net.Uri
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import com.ulpgc.proyectopamn.domain.model.Chat
import com.ulpgc.proyectopamn.domain.model.ChatError
import com.ulpgc.proyectopamn.domain.model.ChatMessage
import com.ulpgc.proyectopamn.domain.model.ChatStatus
import com.ulpgc.proyectopamn.domain.model.MessageType
import com.ulpgc.proyectopamn.domain.model.OfferStatus
import com.ulpgc.proyectopamn.domain.model.PriceOffer
import com.ulpgc.proyectopamn.domain.ports.output.ChatOutputPort
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map

/**
 * Adaptador secundario de Firestore para gestionar chats y mensajes.
 *
 * ```
 * chats/{productId_buyerId}
 *   productId, productTitle, productImage, sellerId, buyerId,
 *   lastMessage, lastMessageType, lastMessageTimestamp, lastSenderId
 *   status                      ("OPEN" | "SALE_IN_PROGRESS" | "PRODUCT_SOLD" | "SALE_COMPLETED")
 *   pendingSaleOfferId          (solo si hay una oferta aceptada sin confirmar)
 *   messages/{id}
 *     senderId, text, timestamp
 *     imageUrl                  (solo en fotos; el archivo está en Storage, `chat_images/{chatId}/...`)
 *     offerPrice, offerStatus   (solo en ofertas)
 * ```
 */
class FirestoreChatAdapter(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val storage: FirebaseStorage = FirebaseStorage.getInstance(),
) : ChatOutputPort {

    private fun chat(chatId: String) = firestore.collection(CHATS).document(chatId)
    private fun messages(chatId: String) = chat(chatId).collection(MESSAGES)

    override suspend fun getOrCreateChat(
        productId: String,
        productTitle: String,
        productImage: String?,
        sellerId: String,
        buyerId: String
    ): Chat {
        val chatId = "${productId}_${buyerId}"
        getChatById(chatId)?.let { return it }

        val newChat = Chat(
            id = chatId,
            productId = productId,
            productTitle = productTitle,
            productImage = productImage,
            sellerId = sellerId,
            buyerId = buyerId,
        )
        chat(chatId).set(newChat.toMap()).awaitTask()
        return newChat
    }

    override suspend fun getChatById(chatId: String): Chat? =
        chat(chatId).get().awaitTask().toChat()

    override fun observeChat(chatId: String): Flow<Chat> = callbackFlow {
        val registration = chat(chatId).addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->
            when {
                error != null -> close(error)
                snapshot == null -> Unit
                // Sin conexión y sin copia en la caché: aún no se sabe nada, se espera.
                !snapshot.exists() && snapshot.metadata.isFromCache -> Unit
                !snapshot.exists() -> close(ChatError.NotFound)
                else -> snapshot.toChat()?.let { trySend(it) }
            }
        }
        awaitClose { registration.remove() }
    }

    override fun observeBuyerChats(buyerId: String): Flow<List<Chat>> = observeChats("buyerId", buyerId)

    override fun observeSellerChats(sellerId: String): Flow<List<Chat>> = observeChats("sellerId", sellerId)

    // Se ordena en el móvil: filtrar y ordenar a la vez en Firestore pide un índice compuesto.
    private fun observeChats(field: String, userId: String): Flow<List<Chat>> =
        firestore.collection(CHATS).whereEqualTo(field, userId).observe()
            .map { docs -> docs.mapNotNull { it.toChat() }.sortedByDescending { it.lastMessageTimestamp } }

    override fun observeMessages(chatId: String): Flow<List<ChatMessage>> =
        messages(chatId).observe()
            .map { docs -> docs.map { it.toMessage(chatId) }.sortedBy { it.timestamp } }

    override suspend fun sendMessage(message: ChatMessage) {
        val document = messages(message.chatId).document()
        // La foto se sube antes: el mensaje nunca apunta a una foto que no existe.
        val imageUrl = message.imageUrl?.let { uploadImage(message.chatId, document.id, it) }
        val saved = message.copy(
            id = document.id,
            imageUrl = imageUrl,
            timestamp = System.currentTimeMillis(),
        )
        // Un "batch": o se guardan el mensaje y el resumen del chat, o ninguno de los dos.
        firestore.batch()
            .set(document, saved.toMap())
            .update(
                chat(message.chatId),
                mapOf(
                    "lastMessage" to saved.text,
                    "lastMessageType" to saved.type.name,
                    "lastMessageTimestamp" to saved.timestamp,
                    "lastSenderId" to saved.senderId,
                ),
            )
            .commit()
            .awaitTask()
    }

    override suspend fun answerOffer(chatId: String, messageId: String, status: OfferStatus) {
        val document = messages(chatId).document(messageId)
        // Una "transacción": lee y escribe sin que nadie se cuele en medio.
        // Así una oferta no se puede contestar dos veces.
        val answered = firestore.runTransaction { transaction ->
            val isPending = transaction.get(document).getString("offerStatus") == OfferStatus.PENDING.name
            if (isPending) transaction.update(document, "offerStatus", status.name)
            isPending
        }.awaitTask()
        if (!answered) throw ChatError.OfferClosed
    }

    override suspend fun setPendingSale(chatId: String, offerMessageId: String?) {
        chat(chatId).update(FIELD_PENDING_SALE, offerMessageId ?: FieldValue.delete()).awaitTask()
    }

    override suspend fun findChatsOfProduct(productId: String): List<Chat> =
        firestore.collection(CHATS).whereEqualTo("productId", productId).get().awaitTask()
            // Sin conexión, una lista vacía de la caché no quiere decir "no hay chats".
            .requireReliable()
            .documents.mapNotNull { it.toChat() }

    override suspend fun updateStatuses(changes: Map<String, ChatStatus>) {
        if (changes.isEmpty()) return
        val batch = firestore.batch()
        changes.forEach { (chatId, status) -> batch.update(chat(chatId), FIELD_STATUS, status.name) }
        batch.commit().awaitTask()
    }

    private suspend fun uploadImage(chatId: String, messageId: String, localUri: String): String {
        val ref = storage.reference.child("chat_images/$chatId/$messageId.jpg")
        ref.putFile(Uri.parse(localUri)).awaitTask()
        return ref.downloadUrl.awaitTask().toString()
    }

    /**
     * Convierte el "listener" de Firestore (que avisa con callbacks) en un Flow.
     * Al dejar de escuchar el Flow se quita el listener: no gasta datos con la pantalla cerrada.
     */
    private fun Query.observe(): Flow<List<DocumentSnapshot>> = callbackFlow {
        val registration = addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->
            when {
                error != null -> close(error)
                snapshot == null -> Unit
                // Vacío y sacado de la caché no significa "no hay nada", sino "aún no lo sé".
                snapshot.isEmpty && snapshot.metadata.isFromCache -> Unit
                else -> trySend(snapshot.documents)
            }
        }
        awaitClose { registration.remove() }
    }

    private fun Chat.toMap(): Map<String, Any> = mapOf(
        "id" to id,
        "productId" to productId,
        "productTitle" to productTitle,
        "productImage" to productImage.orEmpty(),
        "sellerId" to sellerId,
        "buyerId" to buyerId,
        "lastMessage" to lastMessage,
        "lastMessageType" to lastMessageType.name,
        "lastMessageTimestamp" to lastMessageTimestamp,
        "lastSenderId" to lastSenderId,
        FIELD_STATUS to status.name,
    )

    private fun DocumentSnapshot.toChat(): Chat? {
        if (!exists()) return null
        return Chat(
            id = id,
            productId = getString("productId") ?: "",
            productTitle = getString("productTitle") ?: "",
            productImage = getString("productImage")?.ifBlank { null },
            sellerId = getString("sellerId") ?: "",
            buyerId = getString("buyerId") ?: "",
            lastMessage = getString("lastMessage") ?: "",
            lastMessageType = MessageType.entries.find { it.name == getString("lastMessageType") } ?: MessageType.TEXT,
            lastMessageTimestamp = getLong("lastMessageTimestamp") ?: 0L,
            lastSenderId = getString("lastSenderId") ?: "",
            // Los chats de antes no tienen estado: estaban abiertos.
            status = ChatStatus.entries.find { it.name == getString(FIELD_STATUS) } ?: ChatStatus.OPEN,
            pendingSaleOfferId = getString(FIELD_PENDING_SALE)?.ifBlank { null },
        )
    }

    private fun ChatMessage.toMap(): Map<String, Any> = buildMap {
        put("id", id)
        put("chatId", chatId)
        put("senderId", senderId)
        put("text", text)
        put("timestamp", timestamp)
        imageUrl?.let { put("imageUrl", it) }
        offer?.let {
            put("offerPrice", it.priceInCents)
            put("offerStatus", it.status.name)
        }
    }

    private fun DocumentSnapshot.toMessage(chatId: String) = ChatMessage(
        id = id,
        chatId = chatId,
        senderId = getString("senderId") ?: "",
        text = getString("text") ?: "",
        imageUrl = getString("imageUrl"),
        offer = getLong("offerPrice")?.let { price ->
            PriceOffer(
                priceInCents = price,
                // Un estado desconocido se trata como rechazada: mejor eso que poder aceptarla.
                status = OfferStatus.entries.find { it.name == getString("offerStatus") } ?: OfferStatus.REJECTED,
            )
        },
        timestamp = getLong("timestamp") ?: 0L,
        isPending = metadata.hasPendingWrites(),
    )

    private companion object {
        const val CHATS = "chats"
        const val MESSAGES = "messages"
        const val FIELD_STATUS = "status"
        const val FIELD_PENDING_SALE = "pendingSaleOfferId"
    }
}
