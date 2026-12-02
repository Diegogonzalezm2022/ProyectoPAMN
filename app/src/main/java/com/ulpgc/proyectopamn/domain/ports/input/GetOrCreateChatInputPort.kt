package com.ulpgc.proyectopamn.domain.ports.input

import com.ulpgc.proyectopamn.domain.model.Chat
import com.ulpgc.proyectopamn.domain.model.Product

/** Caso de uso: obtener o crear el chat del usuario actual con el vendedor de un producto. */
interface GetOrCreateChatInputPort {
    suspend fun execute(product: Product): Result<Chat>
}
