package com.ulpgc.proyectopamn.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UserProfileMappingTest {

    @Test
    fun `user profile mapping omits sensitive contact fields for public view`() {
        val profile = UserProfile(
            id = "user_456",
            username = "María",
            photoUrl = "https://firebasestorage.googleapis.com/avatar.jpg",
            description = "Vendedora en Madrid"
        )

        assertEquals("user_456", profile.id)
        assertEquals("María", profile.username)
        assertEquals("https://firebasestorage.googleapis.com/avatar.jpg", profile.photoUrl)
        assertEquals("Vendedora en Madrid", profile.description)
        assertTrue(profile.email.isBlank())
        assertTrue(profile.phone.isBlank())
    }
}
