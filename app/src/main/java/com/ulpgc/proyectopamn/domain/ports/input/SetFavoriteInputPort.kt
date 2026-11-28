package com.ulpgc.proyectopamn.domain.ports.input

/**
 * Caso de uso: marcar (`favorite = true`) o desmarcar (`false`) un producto como favorito.
 *
 * Se pasa el estado que se quiere, no "cambia el que tenga": si la petición se repite
 * (dos toques seguidos, un reintento), el resultado es el mismo y no se desincroniza.
 */
interface SetFavoriteInputPort {
    suspend fun execute(productId: String, favorite: Boolean): Result<Unit>
}
