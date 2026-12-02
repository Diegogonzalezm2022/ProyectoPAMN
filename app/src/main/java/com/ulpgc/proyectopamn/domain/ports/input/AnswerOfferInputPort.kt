package com.ulpgc.proyectopamn.domain.ports.input

/** Caso de uso: el comprador acepta o rechaza una oferta. */
interface AnswerOfferInputPort {
    suspend fun execute(chatId: String, messageId: String, accept: Boolean): Result<Unit>
}
