package com.ulpgc.proyectopamn.domain.ports.input

/** El vendedor da por terminada la venta (entrega y pago hechos): el chat se cierra. */
interface CompleteSaleInputPort {
    suspend fun execute(chatId: String): Result<Unit>
}
