package com.ulpgc.proyectopamn.domain.model

/**
 * Aviso de que alguien te ha escrito. Lo trae un push aunque la app esté cerrada.
 *
 * Es más pequeño que [ChatMessage]: solo lo necesario para avisar al usuario,
 * sin tener que ir a la base de datos (con la app cerrada puede no haber tiempo).
 *
 * @param offerPriceInCents Solo en las ofertas.
 */
data class IncomingMessage(
    val chatId: String,
    val senderName: String,
    val productTitle: String,
    val type: MessageType,
    val text: String = "",
    val offerPriceInCents: Long? = null,
)
