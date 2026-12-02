package com.ulpgc.proyectopamn.domain.model

/**
 * Reglas de negocio de un producto.
 *
 * Viven en el dominio para que se cumplan siempre, se cree el producto desde donde se cree.
 */
object ProductValidator {

    fun isValidTitle(title: String): Boolean = title.isNotBlank()

    /** Se permite 0 (regalar algo), pero no precios negativos. */
    fun isValidPrice(priceInCents: Long): Boolean = priceInCents >= 0

    const val MAX_TAGS = 3

    /** Al menos una (si no, los filtros no lo encontrarían) y pocas (si no, la gente las marcaría todas). */
    fun areValidTags(tags: List<ProductTag>): Boolean = tags.distinct().size in 1..MAX_TAGS

    /** Devuelve el primer error que encuentre, o `null` si todo está bien. */
    fun validate(title: String, priceInCents: Long, tags: List<ProductTag>): ProductError? = when {
        !isValidTitle(title) -> ProductError.EmptyTitle
        !isValidPrice(priceInCents) -> ProductError.InvalidPrice
        !areValidTags(tags) -> ProductError.InvalidTags
        else -> null
    }
}
