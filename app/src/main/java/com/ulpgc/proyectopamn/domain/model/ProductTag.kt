package com.ulpgc.proyectopamn.domain.model

/**
 * Etiquetas de producto. Es una lista cerrada: así dos vendedores no escriben
 * "móvil", "Movil" y "teléfono" para lo mismo, y los filtros funcionan siempre.
 */
enum class ProductTag {
    ELECTRONICS,
    FASHION,
    HOME,
    SPORTS,
    BOOKS,
    VEHICLES,
    TOYS,
    MUSIC,
    COLLECTIBLES,
    OTHER,
}
