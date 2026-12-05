package com.ulpgc.proyectopamn.adapters.secondary.network.firebase

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.ulpgc.proyectopamn.adapters.primary.ui.utils.NotificationHelper

/**
 * Servicio de Firebase Cloud Messaging (FCM) para recibir notificaciones push
 * incluso cuando la aplicación está completamente cerrada o matada por el sistema.
 */
class MyFirebaseMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        val productTitle = remoteMessage.data["productTitle"]
            ?: remoteMessage.notification?.title
            ?: "Producto"
        val messageText = remoteMessage.data["messageText"]
            ?: remoteMessage.notification?.body
            ?: "Nuevo mensaje"
        val chatId = remoteMessage.data["chatId"] ?: "push_chat"

        NotificationHelper.showMessageNotification(
            context = applicationContext,
            productTitle = productTitle,
            messageText = messageText,
            chatId = chatId
        )
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        FirebaseFirestore.getInstance()
            .collection("users")
            .document(uid)
            .update("fcmToken", token)
    }
}
