package com.ulpgc.proyectopamn.application.usecase

import com.ulpgc.proyectopamn.domain.model.ProductError
import com.ulpgc.proyectopamn.domain.ports.input.SetFavoriteInputPort
import com.ulpgc.proyectopamn.domain.ports.output.AuthOutputPort
import com.ulpgc.proyectopamn.domain.ports.output.FavoriteOutputPort

class SetFavoriteUseCase(
    private val authOutputPort: AuthOutputPort,
    private val favoriteOutputPort: FavoriteOutputPort,
) : SetFavoriteInputPort {

    override suspend fun execute(productId: String, favorite: Boolean): Result<Unit> {
        // Los favoritos son de cada usuario: sin sesión no hay a quién guardárselos.
        val user = authOutputPort.getCurrentUser()
            ?: return Result.failure(ProductError.NotLoggedIn)
        return runCatching {
            if (favorite) favoriteOutputPort.add(user.id, productId)
            else favoriteOutputPort.remove(user.id, productId)
        }
    }
}
