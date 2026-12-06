package com.ulpgc.proyectopamn.adapters.secondary.network.firebase

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import com.ulpgc.proyectopamn.domain.ports.output.PushTokenOutputPort
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Tokens de Firebase Cloud Messaging, guardados en `users/{uid}/fcmTokens/{token}`.
 * Con el token como id del documento, guardar dos veces el mismo no crea duplicados.
 *
 * Los fallos no se lanzan: quedarse sin avisos no debe impedir entrar o salir de la cuenta.
 * Sin conexión, Firestore guarda la escritura y la envía al volver la red; no hace falta esperarla.
 */
class FirebasePushTokenAdapter(
    private val messaging: FirebaseMessaging = FirebaseMessaging.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
) : PushTokenOutputPort {

    override suspend fun getDeviceToken(): String? = bestEffort { messaging.token.awaitTask() }

    override suspend fun saveToken(userId: String, token: String) {
        bestEffort {
            tokens(userId).document(token)
                .set(mapOf("updatedAt" to FieldValue.serverTimestamp()))
                .awaitTask()
        }
    }

    override suspend fun removeToken(userId: String, token: String) {
        bestEffort { tokens(userId).document(token).delete().awaitTask() }
    }

    private fun tokens(userId: String) =
        firestore.collection(USERS).document(userId).collection(FCM_TOKENS)

    /** Lo intenta un rato; si falla o tarda, sigue sin el resultado. */
    private suspend fun <T> bestEffort(block: suspend () -> T): T? = try {
        withTimeoutOrNull(TIMEOUT_MS) { block() }
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        null
    }

    private companion object {
        const val USERS = "users"
        const val FCM_TOKENS = "fcmTokens"
        const val TIMEOUT_MS = 5_000L
    }
}
