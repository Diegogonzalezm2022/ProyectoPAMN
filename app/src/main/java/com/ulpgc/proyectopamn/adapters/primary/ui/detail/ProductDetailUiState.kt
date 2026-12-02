package com.ulpgc.proyectopamn.adapters.primary.ui.detail

import androidx.annotation.StringRes

/**
 * Lo que el detalle necesita además del producto (que ya llega cargado desde el Home).
 *
 * @param isFavoriteLoading mientras se pregunta a Firebase, el corazón está deshabilitado:
 *   así no se puede pulsar antes de saber si ya era favorito.
 * @param openedChatId se rellena cuando el chat está listo: la pantalla va a él.
 */
data class ProductDetailUiState(
    val isFavorite: Boolean = false,
    val isFavoriteLoading: Boolean = true,
    val isOpeningChat: Boolean = false,
    val openedChatId: String? = null,
    @StringRes val errorRes: Int? = null,
)
