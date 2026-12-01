package com.ulpgc.proyectopamn.application.usecase

import com.ulpgc.proyectopamn.domain.model.Product
import com.ulpgc.proyectopamn.domain.model.ProductError
import com.ulpgc.proyectopamn.domain.ports.input.GetFavoritesInputPort
import com.ulpgc.proyectopamn.domain.ports.output.AuthOutputPort
import com.ulpgc.proyectopamn.domain.ports.output.FavoriteOutputPort
import com.ulpgc.proyectopamn.domain.ports.output.ProductOutputPort

/**
 * Caso de uso para obtener la lista completa de productos favoritos del usuario actual.
 */
class GetFavoritesUseCase(
    private val authOutputPort: AuthOutputPort,
    private val favoriteOutputPort: FavoriteOutputPort,
    private val productOutputPort: ProductOutputPort,
) : GetFavoritesInputPort {

    override suspend fun execute(): Result<List<Product>> = runCatching {
        val user = authOutputPort.getCurrentUser()
            ?: throw ProductError.NotLoggedIn

        val favoriteIds = favoriteOutputPort.getFavorites(user.id)
        favoriteIds.mapNotNull { productId ->
            productOutputPort.findById(productId)
        }
    }
}
