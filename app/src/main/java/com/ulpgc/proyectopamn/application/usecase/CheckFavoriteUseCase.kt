package com.ulpgc.proyectopamn.application.usecase

import com.ulpgc.proyectopamn.domain.model.ProductError
import com.ulpgc.proyectopamn.domain.ports.input.CheckFavoriteInputPort
import com.ulpgc.proyectopamn.domain.ports.output.AuthOutputPort
import com.ulpgc.proyectopamn.domain.ports.output.FavoriteOutputPort

class CheckFavoriteUseCase(
    private val authOutputPort: AuthOutputPort,
    private val favoriteOutputPort: FavoriteOutputPort,
) : CheckFavoriteInputPort {

    override suspend fun execute(productId: String): Result<Boolean> {
        val user = authOutputPort.getCurrentUser()
            ?: return Result.failure(ProductError.NotLoggedIn)
        return runCatching { favoriteOutputPort.isFavorite(user.id, productId) }
    }
}
