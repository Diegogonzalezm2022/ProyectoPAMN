package com.ulpgc.proyectopamn.adapters.primary.ui.detail

import androidx.annotation.StringRes

/**
 * Lo que el detalle necesita además del producto (que ya llega cargado desde el Home).
 *
 * @param isFavoriteLoading mientras se pregunta a Firebase, el corazón está deshabilitado:
 *   así no se puede pulsar antes de saber si ya era favorito.
 */
data class ProductDetailUiState(
    val isFavorite: Boolean = false,
    val isFavoriteLoading: Boolean = true,
    @StringRes val errorRes: Int? = null,
)
