package com.ulpgc.proyectopamn.application.usecase

import com.ulpgc.proyectopamn.domain.model.ChatError
import com.ulpgc.proyectopamn.domain.model.ChatMessage
import com.ulpgc.proyectopamn.domain.model.PriceOffer
import com.ulpgc.proyectopamn.domain.model.ProductValidator
import com.ulpgc.proyectopamn.domain.ports.input.SendOfferInputPort
import com.ulpgc.proyectopamn.domain.ports.output.ChatOutputPort

/** Caso de uso para que el vendedor proponga un precio. */
class SendOfferUseCase(
    private val chatAccess: ChatAccess,
    private val chatOutputPort: ChatOutputPort,
) : SendOfferInputPort {

    override suspend fun execute(chatId: String, priceInCents: Long): Result<Unit> = runCatching {
        if (!ProductValidator.isValidPrice(priceInCents)) throw ChatError.InvalidPrice
        val (userId, chat) = chatAccess.require(chatId)
        // Regla de negocio: las ofertas las lanza el vendedor.
        if (userId != chat.sellerId) throw ChatError.NotSeller
        // Con una venta ya acordada (o el chat cerrado) no se negocia más.
        if (!chat.status.canNegotiate) throw ChatError.ChatClosed
        chatOutputPort.sendMessage(
            ChatMessage(chatId = chatId, senderId = userId, offer = PriceOffer(priceInCents))
        )
    }
}
