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
