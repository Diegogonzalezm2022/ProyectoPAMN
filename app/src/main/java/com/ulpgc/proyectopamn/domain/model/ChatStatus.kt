package com.ulpgc.proyectopamn.domain.model

/**
 * En qué punto está la conversación. Los chats nunca se borran: se cierran.
 *
 * ```
 * OPEN ──(el vendedor confirma la venta)──▶ SALE_IN_PROGRESS ──(venta finalizada)──▶ SALE_COMPLETED
 *   └──(el producto se vende a otra persona)──▶ PRODUCT_SOLD
 * ```
 */
enum class ChatStatus {
    /** Se habla y se negocia con normalidad. */
    OPEN,

    /** Venta acordada con este comprador: siguen hablando para la entrega y el pago. */
    SALE_IN_PROGRESS,

    /** El producto se vendió a otra persona: conversación cerrada. */
    PRODUCT_SOLD,

    /** El vendedor marcó la venta como finalizada: conversación cerrada. */
    SALE_COMPLETED;

    /** Mensajes y fotos: mientras el chat sigue abierto o se está cerrando la venta. */
    val canSendMessages: Boolean get() = this == OPEN || this == SALE_IN_PROGRESS

    /** Ofertas: solo mientras no hay nada acordado. */
    val canNegotiate: Boolean get() = this == OPEN
}
