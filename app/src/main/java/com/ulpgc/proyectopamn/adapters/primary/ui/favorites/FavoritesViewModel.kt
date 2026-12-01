package com.ulpgc.proyectopamn.adapters.primary.ui.favorites

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ulpgc.proyectopamn.R
import com.ulpgc.proyectopamn.domain.ports.input.GetFavoritesInputPort
import com.ulpgc.proyectopamn.domain.ports.input.SetFavoriteInputPort
import kotlinx.coroutines.launch

/**
 * ViewModel para gestionar el listado de productos favoritos del usuario.
 */
class FavoritesViewModel(
    private val getFavorites: GetFavoritesInputPort,
    private val setFavorite: SetFavoriteInputPort,
) : ViewModel() {

    var uiState by mutableStateOf<FavoritesUiState>(FavoritesUiState.Loading)
        private set

    fun loadFavorites() {
        uiState = FavoritesUiState.Loading
        viewModelScope.launch {
            getFavorites.execute().fold(
                onSuccess = { list ->
                    uiState = if (list.isEmpty()) FavoritesUiState.Empty else FavoritesUiState.Success(list)
                },
                onFailure = {
                    uiState = FavoritesUiState.Error(R.string.my_products_error_generic)
                }
            )
        }
    }

    fun onRemoveFavorite(productId: String) {
        viewModelScope.launch {
            setFavorite.execute(productId, false).onSuccess {
                loadFavorites()
            }
        }
    }
}
