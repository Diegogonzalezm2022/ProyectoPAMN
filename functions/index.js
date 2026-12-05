const functions = require("firebase-functions/v1");
const admin = require("firebase-admin");

admin.initializeApp();

/**
 * Cloud Function (v1) que se dispara automáticamente en la nube cuando llega
 * un nuevo mensaje a la subcolección: chats/{chatId}/messages/{messageId}
 */
exports.sendChatNotification = functions.firestore
  .document("chats/{chatId}/messages/{messageId}")
  .onCreate(async (snapshot, context) => {
    const messageData = snapshot.data();
    if (!messageData) return null;

    const chatId = context.params.chatId;
    const senderId = messageData.senderId;
    const messageText = messageData.text || "Nuevo mensaje recibido";

    try {
      const db = admin.firestore();
      const chatDoc = await db.collection("chats").doc(chatId).get();
      if (!chatDoc.exists) return null;

      const chatData = chatDoc.data();
      const productTitle = chatData.productTitle || "Producto";
      const sellerId = chatData.sellerId;
      const buyerId = chatData.buyerId;

      const recipientId = senderId === buyerId ? sellerId : buyerId;

      const userDoc = await db.collection("users").doc(recipientId).get();
      if (!userDoc.exists) return null;

      const recipientToken = userDoc.data()?.fcmToken;
      if (!recipientToken) {
        console.log(`El usuario ${recipientId} no tiene un token FCM registrado.`);
        return null;
      }

      const payload = {
        token: recipientToken,
        notification: {
          title: `Nuevo mensaje sobre: ${productTitle}`,
          body: messageText,
        },
        data: {
          chatId: chatId,
          productTitle: productTitle,
          messageText: messageText,
        },
        android: {
          priority: "high",
          notification: {
            sound: "default",
            channelId: "chat_messages_channel",
          },
        },
      };

      const response = await admin.messaging().send(payload);
      console.log("Notificación Push enviada con éxito:", response);
      return response;
    } catch (error) {
      console.error("Error al procesar la notificación Push:", error);
      return null;
    }
  });
