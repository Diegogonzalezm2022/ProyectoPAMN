package com.ulpgc.proyectopamn.domain.ports.input

/** Caso de uso: ¿el usuario con la sesión iniciada tiene este producto en favoritos? */
interface CheckFavoriteInputPort {
    suspend fun execute(productId: String): Result<Boolean>
}
