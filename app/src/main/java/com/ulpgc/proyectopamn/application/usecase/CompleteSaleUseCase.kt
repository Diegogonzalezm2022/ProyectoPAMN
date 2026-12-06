package com.ulpgc.proyectopamn.application.usecase

import com.ulpgc.proyectopamn.domain.model.ChatError
import com.ulpgc.proyectopamn.domain.model.ChatStatus
import com.ulpgc.proyectopamn.domain.ports.input.CompleteSaleInputPort
import com.ulpgc.proyectopamn.domain.ports.output.ChatOutputPort

/** Caso de uso: el vendedor marca la venta como finalizada y el chat se cierra. */
class CompleteSaleUseCase(
    private val chatAccess: ChatAccess,
    private val chatOutputPort: ChatOutputPort,
) : CompleteSaleInputPort {

    override suspend fun execute(chatId: String): Result<Unit> = runCatching {
        val (userId, chat) = chatAccess.require(chatId)
        // Regla de negocio: solo el vendedor da la venta por terminada.
        if (userId != chat.sellerId) throw ChatError.NotSeller
        if (chat.status != ChatStatus.SALE_IN_PROGRESS) throw ChatError.InvalidSaleState
        chatOutputPort.updateStatuses(mapOf(chatId to ChatStatus.SALE_COMPLETED))
    }
}
