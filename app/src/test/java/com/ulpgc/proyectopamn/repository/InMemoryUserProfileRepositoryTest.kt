package com.ulpgc.proyectopamn.repository

import com.ulpgc.proyectopamn.adapters.secondary.persistence.mock.InMemoryUserProfileRepository
import com.ulpgc.proyectopamn.domain.model.UserProfile
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class InMemoryUserProfileRepositoryTest {

    @Test
    fun `find user profile by id`() = runTest {
        val user1 = UserProfile(id = "u1", username = "Laura", email = "laura@example.com")
        val user2 = UserProfile(id = "u2", username = "Marcos", email = "marcos@example.com")
        val repository = InMemoryUserProfileRepository(listOf(user1, user2))

        val found1 = repository.findById("u1")
        assertNotNull(found1)
        assertEquals("Laura", found1?.username)

        val notFound = repository.findById("u99")
        assertNull(notFound)
    }
}
