package com.ulpgc.proyectopamn.application.usecase

import com.ulpgc.proyectopamn.domain.model.Chat
import com.ulpgc.proyectopamn.domain.model.ChatError
import com.ulpgc.proyectopamn.domain.model.Product
import com.ulpgc.proyectopamn.domain.ports.input.GetOrCreateChatInputPort
import com.ulpgc.proyectopamn.domain.ports.output.AuthOutputPort
import com.ulpgc.proyectopamn.domain.ports.output.ChatOutputPort

/** Caso de uso para obtener o iniciar una conversación sobre un producto. */
class GetOrCreateChatUseCase(
    private val authOutputPort: AuthOutputPort,
    private val chatOutputPort: ChatOutputPort,
) : GetOrCreateChatInputPort {

    override suspend fun execute(product: Product): Result<Chat> = runCatching {
        val user = authOutputPort.getCurrentUser() ?: throw ChatError.NotLoggedIn
        if (product.sellerId == user.id) throw ChatError.OwnProduct
        chatOutputPort.getOrCreateChat(
            productId = product.id,
            productTitle = product.title,
            productImage = product.mainImage,
            sellerId = product.sellerId,
            buyerId = user.id
        )
    }
}
