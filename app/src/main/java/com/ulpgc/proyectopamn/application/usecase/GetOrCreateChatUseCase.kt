package com.ulpgc.proyectopamn.application.usecase

import com.ulpgc.proyectopamn.domain.model.Chat
import com.ulpgc.proyectopamn.domain.model.ProductError
import com.ulpgc.proyectopamn.domain.ports.input.GetOrCreateChatInputPort
import com.ulpgc.proyectopamn.domain.ports.output.AuthOutputPort
import com.ulpgc.proyectopamn.domain.ports.output.ChatOutputPort

/** Caso de uso para obtener o iniciar una conversación sobre un producto. */
class GetOrCreateChatUseCase(
    private val authOutputPort: AuthOutputPort,
    private val chatOutputPort: ChatOutputPort,
) : GetOrCreateChatInputPort {

    override suspend fun execute(
        productId: String,
        productTitle: String,
        productImage: String?,
        sellerId: String
    ): Result<Chat> = runCatching {
        val user = authOutputPort.getCurrentUser() ?: throw ProductError.NotLoggedIn
        chatOutputPort.getOrCreateChat(
            productId = productId,
            productTitle = productTitle,
            productImage = productImage,
            sellerId = sellerId,
            buyerId = user.id
        )
    }
}
