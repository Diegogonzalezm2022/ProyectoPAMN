package com.ulpgc.proyectopamn.usecase

import com.ulpgc.proyectopamn.adapters.secondary.persistence.mock.InMemoryAuthGateway
import com.ulpgc.proyectopamn.adapters.secondary.persistence.mock.InMemoryFavoriteRepository
import com.ulpgc.proyectopamn.adapters.secondary.persistence.mock.InMemoryProductRepository
import com.ulpgc.proyectopamn.application.usecase.CheckFavoriteUseCase
import com.ulpgc.proyectopamn.application.usecase.CreateProductUseCase
import com.ulpgc.proyectopamn.application.usecase.GetFavoritesUseCase
import com.ulpgc.proyectopamn.application.usecase.SetFavoriteUseCase
import com.ulpgc.proyectopamn.domain.model.ProductTag
import com.ulpgc.proyectopamn.domain.model.UserProfile
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FavoritesUseCaseTest {

    private lateinit var authGateway: InMemoryAuthGateway
    private lateinit var favoriteRepository: InMemoryFavoriteRepository
    private lateinit var productRepository: InMemoryProductRepository
    private lateinit var checkFavoriteUseCase: CheckFavoriteUseCase
    private lateinit var setFavoriteUseCase: SetFavoriteUseCase
    private lateinit var getFavoritesUseCase: GetFavoritesUseCase
    private lateinit var createProductUseCase: CreateProductUseCase

    @Before
    fun setUp() {
        authGateway = InMemoryAuthGateway()
        favoriteRepository = InMemoryFavoriteRepository()
        productRepository = InMemoryProductRepository()
        checkFavoriteUseCase = CheckFavoriteUseCase(authGateway, favoriteRepository)
        setFavoriteUseCase = SetFavoriteUseCase(authGateway, favoriteRepository)
        getFavoritesUseCase = GetFavoritesUseCase(authGateway, favoriteRepository, productRepository)
        createProductUseCase = CreateProductUseCase(authGateway, productRepository)
    }

    @Test
    fun `favorite lifecycle test`() = runTest {
        val user = UserProfile(id = "user1", username = "Carlos", email = "carlos@example.com")
        authGateway.register(user, "123456")
        val product = createProductUseCase.execute("Cascos Audio", "Inalámbricos", 4999L, listOf(ProductTag.ELECTRONICS), emptyList()).getOrThrow()

        // 1. Inicialmente no es favorito
        val initialCheck = checkFavoriteUseCase.execute(product.id).getOrThrow()
        assertFalse(initialCheck)

        // 2. Marcar como favorito
        setFavoriteUseCase.execute(product.id, true).getOrThrow()
        val afterAddCheck = checkFavoriteUseCase.execute(product.id).getOrThrow()
        assertTrue(afterAddCheck)

        // 3. Obtener lista de favoritos
        val favorites = getFavoritesUseCase.execute().getOrThrow()
        assertEquals(1, favorites.size)
        assertEquals(product.id, favorites.first().id)

        // 4. Desmarcar como favorito
        setFavoriteUseCase.execute(product.id, false).getOrThrow()
        val finalCheck = checkFavoriteUseCase.execute(product.id).getOrThrow()
        assertFalse(finalCheck)

        val emptyFavorites = getFavoritesUseCase.execute().getOrThrow()
        assertTrue(emptyFavorites.isEmpty())
    }
}
