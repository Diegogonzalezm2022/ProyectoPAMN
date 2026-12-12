package com.ulpgc.proyectopamn.usecase

import com.ulpgc.proyectopamn.adapters.secondary.persistence.mock.InMemoryAuthGateway
import com.ulpgc.proyectopamn.adapters.secondary.persistence.mock.InMemoryProductRepository
import com.ulpgc.proyectopamn.application.usecase.GetMyProductsUseCase
import com.ulpgc.proyectopamn.domain.model.Product
import com.ulpgc.proyectopamn.domain.model.ProductError
import com.ulpgc.proyectopamn.domain.model.UserProfile
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class GetMyProductsUseCaseTest {

    private lateinit var authGateway: InMemoryAuthGateway
    private lateinit var productRepository: InMemoryProductRepository
    private lateinit var getMyProductsUseCase: GetMyProductsUseCase

    @Before
    fun setUp() {
        authGateway = InMemoryAuthGateway()
        productRepository = InMemoryProductRepository()
        getMyProductsUseCase = GetMyProductsUseCase(authGateway, productRepository)
    }

    @Test
    fun `fails when not logged in`() = runTest {
        val result = getMyProductsUseCase.execute()
        assertTrue(result.isFailure)
        assertEquals(ProductError.NotLoggedIn, result.exceptionOrNull())
    }

    @Test
    fun `returns products created by current user`() = runTest {
        val user = UserProfile(id = "seller1", username = "David", email = "david@example.com")
        authGateway.register(user, "123456")

        val p1 = Product(id = "p1", title = "Reloj", sellerId = "seller1")
        val p2 = Product(id = "p2", title = "Gafas", sellerId = "seller1")
        val p3 = Product(id = "p3", title = "Libro", sellerId = "seller2")

        productRepository.save(p1)
        productRepository.save(p2)
        productRepository.save(p3)

        val myProducts = getMyProductsUseCase.execute().getOrThrow()
        assertEquals(2, myProducts.size)
        assertTrue(myProducts.all { it.sellerId == "seller1" })
    }
}
