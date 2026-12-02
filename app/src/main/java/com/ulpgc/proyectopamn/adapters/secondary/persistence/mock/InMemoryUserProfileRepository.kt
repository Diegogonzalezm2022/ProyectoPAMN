package com.ulpgc.proyectopamn.adapters.secondary.persistence.mock

import com.ulpgc.proyectopamn.domain.model.UserProfile
import com.ulpgc.proyectopamn.domain.ports.output.UserProfileOutputPort

/** Perfiles en memoria, para probar sin Firebase. */
class InMemoryUserProfileRepository(
    users: List<UserProfile> = emptyList(),
) : UserProfileOutputPort {
    private val usersById = users.associateBy { it.id }

    override suspend fun findById(userId: String): UserProfile? = usersById[userId]
}
