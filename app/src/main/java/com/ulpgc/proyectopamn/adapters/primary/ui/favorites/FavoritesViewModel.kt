package com.ulpgc.proyectopamn.adapters.primary.ui.favorites

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ulpgc.proyectopamn.R
import com.ulpgc.proyectopamn.domain.model.Product
import com.ulpgc.proyectopamn.domain.ports.input.GetFavoritesInputPort
import com.ulpgc.proyectopamn.domain.ports.input.SetFavoriteInputPort
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * ViewModel para gestionar el listado de productos favoritos del usuario.
 */
class FavoritesViewModel(
    private val getFavorites: GetFavoritesInputPort,
    private val setFavorite: SetFavoriteInputPort,
) : ViewModel() {

    var uiState by mutableStateOf<FavoritesUiState>(FavoritesUiState.Loading)
        private set

    private val eventChannel = Channel<FavoritesEvent>(Channel.BUFFERED)

    /** Avisos de un solo uso: cada uno se enseña una vez. */
    val events: Flow<FavoritesEvent> = eventChannel.receiveAsFlow()

    // Los cambios se guardan de uno en uno y en orden: quitar y deshacer muy rápido no se cruzan.
    private val saveMutex = Mutex()

    fun loadFavorites() {
        // Si ya hay lista, se actualiza sin taparla con el círculo de carga.
        if (uiState !is FavoritesUiState.Success) uiState = FavoritesUiState.Loading
        viewModelScope.launch {
            getFavorites.execute().fold(
                onSuccess = { show(it) },
                onFailure = { uiState = FavoritesUiState.Error(R.string.home_error_generic) }
            )
        }
    }

    /** Desaparece al momento; si falla al guardarlo, vuelve a su sitio y se avisa. */
    fun onRemoveFavorite(product: Product) {
        val index = products().indexOfFirst { it.id == product.id }
        if (index < 0) return
        show(products() - product)
        viewModelScope.launch {
            save(product, favorite = false).fold(
                onSuccess = { eventChannel.send(FavoritesEvent.Removed(product)) },
                onFailure = {
                    insert(product, index)
                    eventChannel.send(FavoritesEvent.SaveFailed)
                },
            )
        }
    }

    /** Vuelve a ser el último añadido, así que va el primero. */
    fun onUndoRemove(product: Product) {
        insert(product, 0)
        viewModelScope.launch {
            save(product, favorite = true).onFailure {
                show(products().filter { it.id != product.id })
                eventChannel.send(FavoritesEvent.SaveFailed)
            }
        }
    }

    private suspend fun save(product: Product, favorite: Boolean): Result<Unit> =
        saveMutex.withLock { setFavorite.execute(product.id, favorite) }

    private fun products(): List<Product> = (uiState as? FavoritesUiState.Success)?.products.orEmpty()

    private fun insert(product: Product, index: Int) {
        val others = products().filter { it.id != product.id }
        show(others.take(index) + product + others.drop(index))
    }

    private fun show(products: List<Product>) {
        uiState = if (products.isEmpty()) FavoritesUiState.Empty else FavoritesUiState.Success(products)
    }
}
