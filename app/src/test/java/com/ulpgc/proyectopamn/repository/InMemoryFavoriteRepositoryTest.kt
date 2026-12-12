package com.ulpgc.proyectopamn.repository

import com.ulpgc.proyectopamn.adapters.secondary.persistence.mock.InMemoryFavoriteRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class InMemoryFavoriteRepositoryTest {

    private lateinit var repository: InMemoryFavoriteRepository

    @Before
    fun setUp() {
        repository = InMemoryFavoriteRepository()
    }

    @Test
    fun `add and remove favorites for user`() = runTest {
        val userId = "user1"
        val productId = "prod1"

        assertFalse(repository.isFavorite(userId, productId))

        repository.add(userId, productId)
        assertTrue(repository.isFavorite(userId, productId))

        val favorites = repository.getFavorites(userId)
        assertEquals(1, favorites.size)
        assertEquals(productId, favorites.first())

        repository.remove(userId, productId)
        assertFalse(repository.isFavorite(userId, productId))
        assertTrue(repository.getFavorites(userId).isEmpty())
    }
}
