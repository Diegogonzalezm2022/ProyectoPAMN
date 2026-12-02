package com.ulpgc.proyectopamn.domain.ports.input

/** Caso de uso: el vendedor propone un precio al comprador. */
interface SendOfferInputPort {
    suspend fun execute(chatId: String, priceInCents: Long): Result<Unit>
}
