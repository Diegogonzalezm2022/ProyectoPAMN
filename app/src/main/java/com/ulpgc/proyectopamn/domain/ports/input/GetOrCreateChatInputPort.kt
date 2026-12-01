package com.ulpgc.proyectopamn.domain.ports.input

import com.ulpgc.proyectopamn.domain.model.Chat

/** Caso de uso: obtener o crear un chat sobre un producto entre comprador y vendedor. */
interface GetOrCreateChatInputPort {
    suspend fun execute(
        productId: String,
        productTitle: String,
        productImage: String?,
        sellerId: String
    ): Result<Chat>
}
