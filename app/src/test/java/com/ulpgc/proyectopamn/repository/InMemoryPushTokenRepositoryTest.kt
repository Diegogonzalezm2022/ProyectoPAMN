package com.ulpgc.proyectopamn.repository

import com.ulpgc.proyectopamn.adapters.secondary.persistence.mock.InMemoryPushTokenRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class InMemoryPushTokenRepositoryTest {

    private lateinit var repository: InMemoryPushTokenRepository

    @Before
    fun setUp() {
        repository = InMemoryPushTokenRepository(deviceToken = "mock-device-token")
    }

    @Test
    fun `getDeviceToken returns configured mock token`() = runTest {
        assertEquals("mock-device-token", repository.getDeviceToken())
    }

    @Test
    fun `saveToken and removeToken manages user tokens`() = runTest {
        val userId = "u1"
        val token1 = "token_abc"
        val token2 = "token_xyz"

        repository.saveToken(userId, token1)
        repository.saveToken(userId, token2)

        val tokens = repository.tokensOf(userId)
        assertEquals(2, tokens.size)
        assertTrue(tokens.contains(token1))
        assertTrue(tokens.contains(token2))

        repository.removeToken(userId, token1)
        val remaining = repository.tokensOf(userId)
        assertEquals(1, remaining.size)
        assertTrue(remaining.contains(token2))
    }
}
