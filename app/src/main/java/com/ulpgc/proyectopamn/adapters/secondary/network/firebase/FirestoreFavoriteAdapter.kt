package com.ulpgc.proyectopamn.adapters.secondary.network.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.ulpgc.proyectopamn.domain.ports.output.FavoriteOutputPort

/**
 * Adaptador Secundario: guarda los favoritos en una subcolección de cada usuario.
 *
 * ```
 * users/{userId}/favorites/{productId}
 *   createdAt: 1764331200000   (para ordenar la pantalla de Favoritos)
 * ```
 *
 * El id del documento **es** el id del producto: así saber si es favorito es leer un
 * documento (sin consultas), y no puede haber el mismo favorito repetido.
 */
class FirestoreFavoriteAdapter(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
) : FavoriteOutputPort {

    private fun favorite(userId: String, productId: String) =
        firestore.collection(USERS).document(userId).collection(FAVORITES).document(productId)

    override suspend fun isFavorite(userId: String, productId: String): Boolean =
        favorite(userId, productId).get().awaitTask().exists()

    override suspend fun add(userId: String, productId: String) {
        favorite(userId, productId).set(mapOf(CREATED_AT to System.currentTimeMillis())).awaitTask()
    }

    override suspend fun remove(userId: String, productId: String) {
        favorite(userId, productId).delete().awaitTask()
    }

    // Se ordena en el móvil y no con `orderBy`: así no se pierden los que no tengan fecha.
    override suspend fun getFavorites(userId: String): List<String> =
        firestore.collection(USERS).document(userId).collection(FAVORITES)
            .get().awaitTask()
            .requireReliable()
            .documents
            .sortedByDescending { it.getLong(CREATED_AT) ?: 0L }
            .map { it.id }

    private companion object {
        const val USERS = "users"
        const val FAVORITES = "favorites"
        const val CREATED_AT = "createdAt"
    }
}
