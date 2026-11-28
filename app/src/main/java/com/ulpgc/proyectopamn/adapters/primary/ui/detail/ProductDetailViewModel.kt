package com.ulpgc.proyectopamn.adapters.primary.ui.detail

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ulpgc.proyectopamn.R
import com.ulpgc.proyectopamn.domain.ports.input.CheckFavoriteInputPort
import com.ulpgc.proyectopamn.domain.ports.input.SetFavoriteInputPort
import kotlinx.coroutines.launch

/** Estado del detalle de un producto: de momento, solo si es favorito. */
class ProductDetailViewModel(
    private val productId: String,
    private val checkFavorite: CheckFavoriteInputPort,
    private val setFavorite: SetFavoriteInputPort,
) : ViewModel() {

    var uiState by mutableStateOf(ProductDetailUiState())
        private set

    private var isSaving = false

    /** Se llama al abrir la pantalla (como en el Home, para no enseñar datos de otra sesión). */
    fun loadFavorite() {
        viewModelScope.launch {
            checkFavorite.execute(productId).fold(
                onSuccess = { uiState = uiState.copy(isFavorite = it, isFavoriteLoading = false) },
                // Si no se puede saber, se deja pulsar igualmente (empieza sin marcar).
                onFailure = { uiState = uiState.copy(isFavoriteLoading = false) },
            )
        }
    }

    fun onFavoriteClick() {
        if (uiState.isFavoriteLoading || isSaving) return
        val wanted = !uiState.isFavorite
        // El corazón cambia al momento (feedback inmediato). Si Firebase falla,
        // vuelve a como estaba y se explica qué ha pasado.
        uiState = uiState.copy(isFavorite = wanted, errorRes = null)
        isSaving = true
        viewModelScope.launch {
            setFavorite.execute(productId, wanted).onFailure {
                uiState = uiState.copy(isFavorite = !wanted, errorRes = R.string.detail_favorite_error)
            }
            isSaving = false
        }
    }
}
