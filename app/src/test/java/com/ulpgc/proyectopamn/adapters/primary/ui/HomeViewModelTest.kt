package com.ulpgc.proyectopamn.adapters.primary.ui

import com.ulpgc.proyectopamn.adapters.primary.ui.home.HomeViewModel
import com.ulpgc.proyectopamn.adapters.secondary.persistence.mock.InMemoryAuthGateway
import com.ulpgc.proyectopamn.adapters.secondary.persistence.mock.InMemoryProductRepository
import com.ulpgc.proyectopamn.application.usecase.GetHomeProductsUseCase
import com.ulpgc.proyectopamn.domain.model.Product
import com.ulpgc.proyectopamn.domain.model.ProductTag
import com.ulpgc.proyectopamn.domain.model.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var authGateway: InMemoryAuthGateway
    private lateinit var productRepository: InMemoryProductRepository
    private lateinit var getHomeProductsUseCase: GetHomeProductsUseCase
    private lateinit var viewModel: HomeViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        authGateway = InMemoryAuthGateway()
        productRepository = InMemoryProductRepository()
        getHomeProductsUseCase = GetHomeProductsUseCase(authGateway, productRepository)
        viewModel = HomeViewModel(getHomeProductsUseCase)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadProducts populates home sections and filters out own products`() = runTest {
        val userMe = UserProfile(id = "user_me", username = "Yo", email = "yo@test.com")
        authGateway.register(userMe, "123456")

        val p1 = Product(id = "p1", title = "Cámara Réflex", priceInCents = 25000L, sellerId = "user_other", tags = listOf(ProductTag.ELECTRONICS))
        val p2 = Product(id = "p2", title = "Mi Libro", priceInCents = 500L, sellerId = "user_me", tags = listOf(ProductTag.BOOKS))
        productRepository.save(p1)
        productRepository.save(p2)

        viewModel.loadProducts()

        assertFalse(viewModel.uiState.isLoading)
        assertTrue(viewModel.uiState.sections.isNotEmpty())
        val firstSection = viewModel.uiState.sections.first()
        assertEquals(1, firstSection.products.size)
        assertEquals("p1", firstSection.products.first().id)
    }

    @Test
    fun `onQueryChange filters searchResults without diacritics`() = runTest {
        val userMe = UserProfile(id = "user_me", username = "Yo", email = "yo@test.com")
        authGateway.register(userMe, "123456")

        val p1 = Product(id = "p1", title = "Cámara de fotos", priceInCents = 15000L, sellerId = "other")
        val p2 = Product(id = "p2", title = "Bicicleta", priceInCents = 8000L, sellerId = "other")
        productRepository.save(p1)
        productRepository.save(p2)

        viewModel.loadProducts()

        // Buscar "camara" debe encontrar "Cámara de fotos"
        viewModel.onQueryChange("camara")

        val results = viewModel.uiState.searchResults
        assertEquals(1, results.size)
        assertEquals("p1", results.first().id)
    }
}
