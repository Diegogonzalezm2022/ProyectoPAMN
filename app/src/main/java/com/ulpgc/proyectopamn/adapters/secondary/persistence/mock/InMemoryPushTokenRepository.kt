package com.ulpgc.proyectopamn.adapters.secondary.persistence.mock

import com.ulpgc.proyectopamn.domain.ports.output.PushTokenOutputPort

/** Tokens en memoria para probar sin Firebase. */
class InMemoryPushTokenRepository(
    private val deviceToken: String = "token-de-prueba",
) : PushTokenOutputPort {

    private val tokensByUser = mutableMapOf<String, MutableSet<String>>()

    override suspend fun getDeviceToken(): String = deviceToken

    override suspend fun saveToken(userId: String, token: String) {
        tokensByUser.getOrPut(userId) { mutableSetOf() }.add(token)
    }

    override suspend fun removeToken(userId: String, token: String) {
        tokensByUser[userId]?.remove(token)
    }

    fun tokensOf(userId: String): Set<String> = tokensByUser[userId].orEmpty()
}
