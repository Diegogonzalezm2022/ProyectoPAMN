package com.ulpgc.proyectopamn.adapters.secondary.network.firebase

import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.QuerySnapshot
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import java.io.IOException

/**
 * Convierte una `Task` de Firebase (que avisa con callbacks) en una función `suspend`,
 * para poder escribir `val doc = query.get().awaitTask()` en vez de anidar listeners.
 *
 * Compartida por todos los adaptadores de Firebase.
 */
internal suspend fun <T> Task<T>.awaitTask(): T = suspendCancellableCoroutine { continuation ->
    addOnSuccessListener { result -> continuation.resume(result) }
    addOnFailureListener { exception -> continuation.resumeWithException(exception) }
}

/**
 * Sin conexión, Firestore no falla: devuelve lo que tenga en la caché, aunque sea nada.
 * Un resultado vacío sacado de la caché significa "no lo sé", así que se trata como error.
 */
internal fun QuerySnapshot.requireReliable(): QuerySnapshot {
    if (isEmpty && metadata.isFromCache) throw IOException("Sin conexión y sin datos en la caché")
    return this
}
