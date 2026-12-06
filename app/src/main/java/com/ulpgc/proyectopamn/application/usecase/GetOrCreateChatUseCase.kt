package com.ulpgc.proyectopamn.application.usecase

import com.ulpgc.proyectopamn.domain.model.Chat
import com.ulpgc.proyectopamn.domain.model.ChatError
import com.ulpgc.proyectopamn.domain.model.Product
import com.ulpgc.proyectopamn.domain.model.ProductStatus
import com.ulpgc.proyectopamn.domain.ports.input.GetOrCreateChatInputPort
import com.ulpgc.proyectopamn.domain.ports.output.AuthOutputPort
import com.ulpgc.proyectopamn.domain.ports.output.ChatOutputPort
import com.ulpgc.proyectopamn.domain.ports.output.ProductOutputPort

/** Caso de uso para obtener o iniciar una conversación sobre un producto. */
class GetOrCreateChatUseCase(
    private val authOutputPort: AuthOutputPort,
    private val chatOutputPort: ChatOutputPort,
    private val productOutputPort: ProductOutputPort,
) : GetOrCreateChatInputPort {

    override suspend fun execute(product: Product): Result<Chat> = runCatching {
        val user = authOutputPort.getCurrentUser() ?: throw ChatError.NotLoggedIn
        if (product.sellerId == user.id) throw ChatError.OwnProduct
        // Se mira el estado actual: el producto de la pantalla puede ser de hace un rato.
        val current = productOutputPort.findById(product.id) ?: product
        if (current.status == ProductStatus.SOLD) throw ChatError.ProductSold
        chatOutputPort.getOrCreateChat(
            productId = product.id,
            productTitle = product.title,
            productImage = product.mainImage,
            sellerId = product.sellerId,
            buyerId = user.id
        )
    }
}
