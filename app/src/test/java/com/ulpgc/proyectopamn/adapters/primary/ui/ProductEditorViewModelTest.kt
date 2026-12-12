package com.ulpgc.proyectopamn.adapters.primary.ui

import com.ulpgc.proyectopamn.adapters.primary.ui.editor.ProductEditorViewModel
import com.ulpgc.proyectopamn.adapters.secondary.persistence.mock.InMemoryAuthGateway
import com.ulpgc.proyectopamn.adapters.secondary.persistence.mock.InMemoryProductRepository
import com.ulpgc.proyectopamn.application.usecase.CreateProductUseCase
import com.ulpgc.proyectopamn.application.usecase.UpdateProductUseCase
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
class ProductEditorViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var authGateway: InMemoryAuthGateway
    private lateinit var productRepository: InMemoryProductRepository
    private lateinit var createProductUseCase: CreateProductUseCase
    private lateinit var updateProductUseCase: UpdateProductUseCase

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        authGateway = InMemoryAuthGateway()
        productRepository = InMemoryProductRepository()
        createProductUseCase = CreateProductUseCase(authGateway, productRepository)
        updateProductUseCase = UpdateProductUseCase(authGateway, productRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `editing fields updates uiState and detects changes`() = runTest {
        val viewModel = ProductEditorViewModel(createProductUseCase, updateProductUseCase, productToEdit = null)

        assertFalse(viewModel.uiState.hasChanges)
        viewModel.onTitleChange("Balón de Fútbol")
        assertTrue(viewModel.uiState.hasChanges)
        assertEquals("Balón de Fútbol", viewModel.uiState.title)

        viewModel.onPriceChange("15,50")
        assertEquals("15,50", viewModel.uiState.priceText)
    }

    @Test
    fun `saving new product succeeds with valid data`() = runTest {
        val userMe = UserProfile(id = "user_me", username = "Yo", email = "yo@test.com")
        authGateway.register(userMe, "123456")

        val viewModel = ProductEditorViewModel(createProductUseCase, updateProductUseCase, productToEdit = null)
        viewModel.onTitleChange("Cascos Bluetooth")
        viewModel.onDescriptionChange("Inalámbricos")
        viewModel.onPriceChange("29,99")
        viewModel.onTagClick(ProductTag.ELECTRONICS)

        viewModel.onSave()

        val savedProducts = productRepository.findBySeller("user_me")
        assertEquals(1, savedProducts.size)
        assertEquals("Cascos Bluetooth", savedProducts.first().title)
        assertEquals(2999L, savedProducts.first().priceInCents)
    }
}
