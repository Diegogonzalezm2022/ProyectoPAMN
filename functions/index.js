const functions = require("firebase-functions/v1");
const { initializeApp } = require("firebase-admin/app");
const { getFirestore } = require("firebase-admin/firestore");
const { getMessaging } = require("firebase-admin/messaging");

initializeApp();

/**
 * Cloud Function que se dispara al crear un nuevo mensaje en chats/{chatId}/messages/{messageId}
 * Envía un mensaje FCM de tipo 'data-only' para evitar duplicidades y procesarlo de forma limpia.
 */
exports.sendChatNotification = functions
  .region("europe-west1")
  .firestore.document("chats/{chatId}/messages/{messageId}")
  .onCreate(async (snapshot, context) => {
    console.log("=== sendChatNotification activado para mensaje ID:", context.params.messageId);

    const messageData = snapshot.data();
    if (!messageData) return null;

    const chatId = context.params.chatId;
    const senderId = messageData.senderId;
    const messageText = messageData.text || "Nuevo mensaje recibido";

    try {
      const db = getFirestore();
      const chatDoc = await db.collection("chats").doc(chatId).get();
      if (!chatDoc.exists) return null;

      const chatData = chatDoc.data();
      const productTitle = chatData.productTitle || "Producto";
      const sellerId = chatData.sellerId;
      const buyerId = chatData.buyerId;

      const recipientId = (senderId === buyerId) ? sellerId : buyerId;

      const userDoc = await db.collection("users").doc(recipientId).get();
      if (!userDoc.exists) return null;

      const recipientToken = userDoc.data()?.fcmToken;
      if (!recipientToken) {
        console.log(`El usuario ${recipientId} no tiene un fcmToken registrado.`);
        return null;
      }

      const payload = {
        token: recipientToken,
        data: {
          chatId: chatId,
          productTitle: productTitle,
          messageText: messageText,
        },
        android: {
          priority: "high",
        },
      };

      const response = await getMessaging().send(payload);
      console.log("Notificación Push enviada correctamente por FCM:", response);
      return response;
    } catch (error) {
      console.error("Error crítico al enviar la notificación Push:", error);
      return null;
    }
  });
