package com.ulpgc.proyectopamn.adapters.primary.ui.detail

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ulpgc.proyectopamn.R
import com.ulpgc.proyectopamn.domain.model.ChatError
import com.ulpgc.proyectopamn.domain.model.Product
import com.ulpgc.proyectopamn.domain.ports.input.CheckFavoriteInputPort
import com.ulpgc.proyectopamn.domain.ports.input.GetOrCreateChatInputPort
import com.ulpgc.proyectopamn.domain.ports.input.SetFavoriteInputPort
import kotlinx.coroutines.launch

/** Estado del detalle de un producto: si es favorito y la apertura del chat. */
class ProductDetailViewModel(
    private val product: Product,
    private val checkFavorite: CheckFavoriteInputPort,
    private val setFavorite: SetFavoriteInputPort,
    private val openChat: GetOrCreateChatInputPort,
) : ViewModel() {

    var uiState by mutableStateOf(ProductDetailUiState())
        private set

    private var isSaving = false

    /** Se llama al abrir la pantalla (como en el Home, para no enseñar datos de otra sesión). */
    fun loadFavorite() {
        viewModelScope.launch {
            checkFavorite.execute(product.id).fold(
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
            setFavorite.execute(product.id, wanted).onFailure {
                uiState = uiState.copy(isFavorite = !wanted, errorRes = R.string.detail_favorite_error)
            }
            isSaving = false
        }
    }

    /** Abre (o crea) el chat. Mientras tanto el botón está bloqueado, para no pulsarlo dos veces. */
    fun onChatClick() {
        if (uiState.isOpeningChat) return
        uiState = uiState.copy(isOpeningChat = true, errorRes = null)
        viewModelScope.launch {
            uiState = openChat.execute(product).fold(
                onSuccess = { uiState.copy(isOpeningChat = false, openedChatId = it.id) },
                onFailure = { error ->
                    val messageRes = if (error == ChatError.ProductSold) R.string.detail_chat_error_sold
                    else R.string.detail_chat_error
                    uiState.copy(isOpeningChat = false, errorRes = messageRes)
                },
            )
        }
    }

    /** La pantalla ya ha ido al chat: si se vuelve al detalle, no tiene que abrirse otra vez solo. */
    fun onChatOpened() {
        uiState = uiState.copy(openedChatId = null)
    }
}
