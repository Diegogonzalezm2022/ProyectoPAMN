package com.ulpgc.proyectopamn.domain.ports.input

import com.ulpgc.proyectopamn.domain.model.Product

/** Caso de uso: obtener la lista de productos favoritos del usuario autenticado. */
interface GetFavoritesInputPort {
    suspend fun execute(): Result<List<Product>>
}
