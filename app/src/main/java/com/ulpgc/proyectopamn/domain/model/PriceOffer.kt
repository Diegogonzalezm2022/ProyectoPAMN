package com.ulpgc.proyectopamn.domain.model

/** Oferta de precio que el vendedor hace al comprador dentro del chat. */
data class PriceOffer(
    val priceInCents: Long,
    val status: OfferStatus = OfferStatus.PENDING,
)

enum class OfferStatus { PENDING, ACCEPTED, REJECTED }

/**
 * Oferta que todavía se puede contestar, si la hay.
 *
 * Regla de negocio: una oferta nueva sustituye a las anteriores. Así el comprador
 * no puede aceptar una oferta vieja cuando ya hay otra encima de la mesa.
 */
fun List<ChatMessage>.openOffer(): ChatMessage? =
    lastOrNull { it.offer != null }?.takeIf { it.offer?.status == OfferStatus.PENDING }
