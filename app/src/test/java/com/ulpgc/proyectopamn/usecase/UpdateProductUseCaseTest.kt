package com.ulpgc.proyectopamn.usecase

import com.ulpgc.proyectopamn.adapters.secondary.persistence.mock.InMemoryAuthGateway
import com.ulpgc.proyectopamn.adapters.secondary.persistence.mock.InMemoryProductRepository
import com.ulpgc.proyectopamn.application.usecase.CreateProductUseCase
import com.ulpgc.proyectopamn.application.usecase.UpdateProductUseCase
import com.ulpgc.proyectopamn.domain.model.ProductError
import com.ulpgc.proyectopamn.domain.model.ProductTag
import com.ulpgc.proyectopamn.domain.model.UserProfile
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class UpdateProductUseCaseTest {

    private lateinit var authGateway: InMemoryAuthGateway
    private lateinit var productRepository: InMemoryProductRepository
    private lateinit var createProductUseCase: CreateProductUseCase
    private lateinit var updateProductUseCase: UpdateProductUseCase

    @Before
    fun setUp() {
        authGateway = InMemoryAuthGateway()
        productRepository = InMemoryProductRepository()
        createProductUseCase = CreateProductUseCase(authGateway, productRepository)
        updateProductUseCase = UpdateProductUseCase(authGateway, productRepository)
    }

    @Test
    fun `fails to update when user does not own product`() = runTest {
        val user1 = UserProfile(id = "user1", username = "Owner", email = "owner@example.com")
        val user2 = UserProfile(id = "user2", username = "Hacker", email = "hacker@example.com")

        authGateway.register(user1, "123456")
        val product = createProductUseCase.execute("Lámpara", "Moderna", 2500L, listOf(ProductTag.HOME), emptyList()).getOrThrow()

        // Cambiar a usuario 2
        authGateway.register(user2, "123456")

        val result = updateProductUseCase.execute(product.id, "Lámpara Hackeada", "Moderna", 100L, listOf(ProductTag.HOME), emptyList())
        assertTrue(result.isFailure)
        assertEquals(ProductError.NotOwner, result.exceptionOrNull())
    }

    @Test
    fun `succeeds updating product owned by user`() = runTest {
        val user = UserProfile(id = "user1", username = "Owner", email = "owner@example.com")
        authGateway.register(user, "123456")

        val product = createProductUseCase.execute("Lámpara", "Moderna", 2500L, listOf(ProductTag.HOME), emptyList()).getOrThrow()

        val updateResult = updateProductUseCase.execute(product.id, "Lámpara de pie", "Casi nueva", 3000L, listOf(ProductTag.HOME), listOf("img2"))
        assertTrue(updateResult.isSuccess)

        val updatedProduct = updateResult.getOrNull()
        assertEquals("Lámpara de pie", updatedProduct?.title)
        assertEquals(3000L, updatedProduct?.priceInCents)
        assertEquals("Casi nueva", updatedProduct?.description)
    }
}
