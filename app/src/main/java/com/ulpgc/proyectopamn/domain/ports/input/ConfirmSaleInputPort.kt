package com.ulpgc.proyectopamn.domain.ports.input

/**
 * El vendedor responde al aviso de "oferta aceptada".
 *
 * @param removeFromSale `true`: el producto se marca como vendido, deja de salir en las búsquedas
 * y se cierran los demás chats. `false`: lo sigue vendiendo (tiene más unidades iguales).
 * En los dos casos, con este comprador se pasa a "venta en curso".
 */
interface ConfirmSaleInputPort {
    suspend fun execute(chatId: String, removeFromSale: Boolean): Result<Unit>
}
