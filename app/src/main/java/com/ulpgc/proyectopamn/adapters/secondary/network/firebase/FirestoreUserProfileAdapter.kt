package com.ulpgc.proyectopamn.adapters.secondary.network.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.ulpgc.proyectopamn.domain.model.UserProfile
import com.ulpgc.proyectopamn.domain.ports.output.UserProfileOutputPort

/** Adaptador Secundario: lee de Firestore el perfil de otra persona. */
class FirestoreUserProfileAdapter(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
) : UserProfileOutputPort {

    override suspend fun findById(userId: String): UserProfile? {
        val doc = firestore.collection("users").document(userId).get().awaitTask()
        if (!doc.exists()) return null
        // Solo lo que se enseña a los demás: ni email ni teléfono.
        return UserProfile(
            id = doc.id,
            username = doc.getString("username") ?: "",
            photoUrl = doc.getString("photoUrl") ?: "",
            description = doc.getString("description") ?: "",
        )
    }
}
