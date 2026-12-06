package com.ulpgc.proyectopamn.application.usecase

import com.ulpgc.proyectopamn.domain.model.ChatError
import com.ulpgc.proyectopamn.domain.model.OfferStatus
import com.ulpgc.proyectopamn.domain.model.openOffer
import com.ulpgc.proyectopamn.domain.ports.input.AnswerOfferInputPort
import com.ulpgc.proyectopamn.domain.ports.output.ChatOutputPort
import kotlinx.coroutines.flow.first

/** Caso de uso para que el comprador acepte o rechace una oferta. */
class AnswerOfferUseCase(
    private val chatAccess: ChatAccess,
    private val chatOutputPort: ChatOutputPort,
) : AnswerOfferInputPort {

    override suspend fun execute(chatId: String, messageId: String, accept: Boolean): Result<Unit> = runCatching {
        val (userId, chat) = chatAccess.require(chatId)
        if (userId != chat.buyerId) throw ChatError.NotBuyer
        if (!chat.status.canNegotiate) throw ChatError.OfferClosed
        // Solo se contesta la última oferta: si el vendedor ha mandado otra, esta ya no vale.
        val open = chatOutputPort.observeMessages(chatId).first().openOffer()
        if (open?.id != messageId) throw ChatError.OfferClosed
        chatOutputPort.answerOffer(
            chatId, messageId, if (accept) OfferStatus.ACCEPTED else OfferStatus.REJECTED,
        )
        // Oferta aceptada: el vendedor tiene que decidir si quita el producto de la venta.
        if (accept) chatOutputPort.setPendingSale(chatId, messageId)
    }
}
