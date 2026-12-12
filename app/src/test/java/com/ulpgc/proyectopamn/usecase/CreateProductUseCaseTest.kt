package com.ulpgc.proyectopamn.usecase

import com.ulpgc.proyectopamn.adapters.secondary.persistence.mock.InMemoryAuthGateway
import com.ulpgc.proyectopamn.adapters.secondary.persistence.mock.InMemoryProductRepository
import com.ulpgc.proyectopamn.application.usecase.CreateProductUseCase
import com.ulpgc.proyectopamn.domain.model.ProductError
import com.ulpgc.proyectopamn.domain.model.ProductTag
import com.ulpgc.proyectopamn.domain.model.UserProfile
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CreateProductUseCaseTest {

    private lateinit var authGateway: InMemoryAuthGateway
    private lateinit var productRepository: InMemoryProductRepository
    private lateinit var createProductUseCase: CreateProductUseCase

    @Before
    fun setUp() {
        authGateway = InMemoryAuthGateway()
        productRepository = InMemoryProductRepository()
        createProductUseCase = CreateProductUseCase(authGateway, productRepository)
    }

    @Test
    fun `create product fails when user is not logged in`() = runTest {
        val result = createProductUseCase.execute("Bicicleta", "Bici de montaña", 10000L, listOf(ProductTag.SPORTS), emptyList())
        assertTrue(result.isFailure)
        assertEquals(ProductError.NotLoggedIn, result.exceptionOrNull())
    }

    @Test
    fun `create product fails when title is blank`() = runTest {
        val user = UserProfile(id = "user1", username = "Ana", email = "ana@example.com")
        authGateway.register(user, "123456")
        val result = createProductUseCase.execute("   ", "Descripción", 10000L, listOf(ProductTag.SPORTS), emptyList())
        assertTrue(result.isFailure)
        assertEquals(ProductError.EmptyTitle, result.exceptionOrNull())
    }

    @Test
    fun `create product succeeds when inputs are valid`() = runTest {
        val user = UserProfile(id = "user1", username = "Ana", email = "ana@example.com")
        authGateway.register(user, "123456")
        val result = createProductUseCase.execute("Bicicleta", "Bici en buen estado", 15000L, listOf(ProductTag.ELECTRONICS), listOf("uri_foto_1"))
        assertTrue(result.isSuccess)
        val product = result.getOrNull()
        assertTrue(product != null)
        assertEquals("Bicicleta", product?.title)
        assertEquals(15000L, product?.priceInCents)
        assertEquals(user.id, product?.sellerId)
    }
}
