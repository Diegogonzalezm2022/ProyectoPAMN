package com.ulpgc.proyectopamn.adapters.secondary.network.firebase

import android.content.Context
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.ulpgc.proyectopamn.adapters.primary.ui.utils.NotificationHelper

/**
 * Escuchador global de chats para notificaciones de segundo plano y notificaciones en tiempo real.
 * Escucha las colecciones de chats del usuario activo incluso cuando navega por la app o está fuera del chat.
 */
object GlobalChatNotificationListener {
    private var buyerListener: ListenerRegistration? = null
    private var sellerListener: ListenerRegistration? = null
    private var currentUserId: String? = null

    fun startListening(context: Context, userId: String) {
        if (currentUserId == userId && (buyerListener != null || sellerListener != null)) return
        stopListening()
        currentUserId = userId

        val firestore = FirebaseFirestore.getInstance()

        // Escuchar chats donde el usuario es comprador
        buyerListener = firestore.collection("chats")
            .whereEqualTo("buyerId", userId)
            .addSnapshotListener { snapshots, error ->
                if (error != null || snapshots == null) return@addSnapshotListener
                for (dc in snapshots.documentChanges) {
                    if (dc.type == DocumentChange.Type.MODIFIED || dc.type == DocumentChange.Type.ADDED) {
                        val lastSenderId = dc.document.getString("lastSenderId") ?: ""
                        val lastMessage = dc.document.getString("lastMessage") ?: ""
                        val productTitle = dc.document.getString("productTitle") ?: "Producto"
                        val chatId = dc.document.id

                        if (lastSenderId.isNotBlank() && lastSenderId != userId && lastMessage.isNotBlank()) {
                            NotificationHelper.showMessageNotification(
                                context = context.applicationContext,
                                productTitle = productTitle,
                                messageText = lastMessage,
                                chatId = chatId
                            )
                        }
                    }
                }
            }

        // Escuchar chats donde el usuario es vendedor
        sellerListener = firestore.collection("chats")
            .whereEqualTo("sellerId", userId)
            .addSnapshotListener { snapshots, error ->
                if (error != null || snapshots == null) return@addSnapshotListener
                for (dc in snapshots.documentChanges) {
                    if (dc.type == DocumentChange.Type.MODIFIED || dc.type == DocumentChange.Type.ADDED) {
                        val lastSenderId = dc.document.getString("lastSenderId") ?: ""
                        val lastMessage = dc.document.getString("lastMessage") ?: ""
                        val productTitle = dc.document.getString("productTitle") ?: "Producto"
                        val chatId = dc.document.id

                        if (lastSenderId.isNotBlank() && lastSenderId != userId && lastMessage.isNotBlank()) {
                            NotificationHelper.showMessageNotification(
                                context = context.applicationContext,
                                productTitle = productTitle,
                                messageText = lastMessage,
                                chatId = chatId
                            )
                        }
                    }
                }
            }
    }

    fun stopListening() {
        buyerListener?.remove()
        sellerListener?.remove()
        buyerListener = null
        sellerListener = null
        currentUserId = null
    }
}
