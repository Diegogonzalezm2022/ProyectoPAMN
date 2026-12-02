package com.ulpgc.proyectopamn.adapters.primary.ui.favorites

import androidx.annotation.StringRes
import com.ulpgc.proyectopamn.domain.model.Product

/**
 * Estado de la pantalla de productos favoritos.
 */
sealed interface FavoritesUiState {
    data object Loading : FavoritesUiState
    data object Empty : FavoritesUiState
    data class Success(val products: List<Product>) : FavoritesUiState
    data class Error(@StringRes val messageRes: Int) : FavoritesUiState
}

/** Aviso que sale abajo un momento (Snackbar). */
sealed interface FavoritesEvent {
    /** Se ha quitado un favorito: se ofrece deshacer. */
    data class Removed(val product: Product) : FavoritesEvent
    /** No se ha podido guardar el cambio. */
    data object SaveFailed : FavoritesEvent
}
