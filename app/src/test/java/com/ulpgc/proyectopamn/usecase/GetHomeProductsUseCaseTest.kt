package com.ulpgc.proyectopamn.usecase

import com.ulpgc.proyectopamn.adapters.secondary.persistence.mock.InMemoryAuthGateway
import com.ulpgc.proyectopamn.adapters.secondary.persistence.mock.InMemoryProductRepository
import com.ulpgc.proyectopamn.application.usecase.GetHomeProductsUseCase
import com.ulpgc.proyectopamn.domain.model.Product
import com.ulpgc.proyectopamn.domain.model.ProductError
import com.ulpgc.proyectopamn.domain.model.ProductStatus
import com.ulpgc.proyectopamn.domain.model.UserProfile
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class GetHomeProductsUseCaseTest {

    private lateinit var authGateway: InMemoryAuthGateway
    private lateinit var productRepository: InMemoryProductRepository
    private lateinit var getHomeProductsUseCase: GetHomeProductsUseCase

    @Before
    fun setUp() {
        authGateway = InMemoryAuthGateway()
        productRepository = InMemoryProductRepository()
        getHomeProductsUseCase = GetHomeProductsUseCase(authGateway, productRepository)
    }

    @Test
    fun `fails when user is not logged in`() = runTest {
        val result = getHomeProductsUseCase.execute()
        assertTrue(result.isFailure)
        assertEquals(ProductError.NotLoggedIn, result.exceptionOrNull())
    }

    @Test
    fun `excludes current user products and sold products`() = runTest {
        val currentUser = UserProfile(id = "user_me", username = "Me", email = "me@example.com")
        authGateway.register(currentUser, "123456")

        val p1 = Product(id = "p1", title = "Bici de Juan", sellerId = "user_other", status = ProductStatus.AVAILABLE)
        val p2 = Product(id = "p2", title = "Mi Bici", sellerId = "user_me", status = ProductStatus.AVAILABLE)
        val p3 = Product(id = "p3", title = "Bici Vendida", sellerId = "user_other", status = ProductStatus.SOLD)

        productRepository.save(p1)
        productRepository.save(p2)
        productRepository.save(p3)

        val result = getHomeProductsUseCase.execute().getOrThrow()
        assertEquals(1, result.size)
        assertEquals("p1", result.first().id)
        assertFalse(result.any { it.sellerId == "user_me" })
    }
}
