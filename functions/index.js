/**
 * Cloud Function que manda el aviso push cuando alguien escribe en un chat.
 *
 * Es el "sujeto" del patrón Observer en el lado del servidor: Firestore le avisa de cada
 * mensaje nuevo y él avisa a los móviles del destinatario, aunque tengan la app cerrada.
 * El móvil no puede hacerlo solo: con la app cerrada no hay nadie escuchando a Firestore.
 */
const {setGlobalOptions} = require("firebase-functions/v2");
const {onDocumentCreated} = require("firebase-functions/v2/firestore");
const {logger} = require("firebase-functions");
const {initializeApp} = require("firebase-admin/app");
const {getFirestore} = require("firebase-admin/firestore");
const {getMessaging} = require("firebase-admin/messaging");

initializeApp();

// Misma región que la base de datos de Firestore (la comprobó mi compañero al desplegar).
// Límite de instancias: en un proyecto de clase evita sustos en la factura.
setGlobalOptions({region: "europe-west1", maxInstances: 5});

/** Tokens que FCM da por muertos (app desinstalada, token caducado...): se borran. */
const DEAD_TOKEN_ERRORS = new Set([
  "messaging/registration-token-not-registered",
  "messaging/invalid-registration-token",
]);

exports.notifyNewChatMessage = onDocumentCreated(
    "chats/{chatId}/messages/{messageId}",
    async (event) => {
      const message = event.data?.data();
      if (!message) return;
      const {chatId} = event.params;
      const db = getFirestore();

      const chat = (await db.doc(`chats/${chatId}`).get()).data();
      if (!chat) return;

      // El destinatario es "el otro" del chat.
      const senderId = message.senderId;
      const recipientId = senderId === chat.buyerId ? chat.sellerId : chat.buyerId;
      if (!recipientId || recipientId === senderId) return;

      const [sender, tokensSnapshot] = await Promise.all([
        db.doc(`users/${senderId}`).get(),
        db.collection(`users/${recipientId}/fcmTokens`).get(),
      ]);
      const tokens = tokensSnapshot.docs.map((doc) => doc.id);
      if (tokens.length === 0) return;

      // Mensaje "solo datos": la app decide cómo enseñarlo (textos, icono, abrir el chat...).
      // En FCM todos los valores tienen que ser texto.
      const data = {
        chatId,
        senderName: sender.get("username") ?? "",
        productTitle: chat.productTitle ?? "",
        type: typeOf(message),
        text: message.text ?? "",
        offerPrice: message.offerPrice != null ? String(message.offerPrice) : "",
      };

      const response = await getMessaging().sendEachForMulticast({
        tokens,
        data,
        // Prioridad alta: Android despierta la app aunque el móvil esté en reposo.
        android: {priority: "high"},
      });

      const deadTokens = response.responses
          .map((result, i) => (!result.success && DEAD_TOKEN_ERRORS.has(result.error?.code) ? tokens[i] : null))
          .filter((token) => token !== null);
      await Promise.all(
          deadTokens.map((token) => db.doc(`users/${recipientId}/fcmTokens/${token}`).delete()),
      );
      logger.info(`Chat ${chatId}: ${response.successCount} avisos enviados, ${deadTokens.length} tokens borrados`);
    },
);

/** Mismo criterio que `ChatMessage.type` en la app. */
function typeOf(message) {
  if (message.offerPrice != null) return "OFFER";
  if (message.imageUrl) return "PHOTO";
  return "TEXT";
}
