package com.ulpgc.proyectopamn.adapters.primary.ui.chats

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.ulpgc.proyectopamn.R
import com.ulpgc.proyectopamn.domain.ports.input.GetUserChatsInputPort
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** ViewModel para gestionar las dos pestañas de conversaciones (Comprador vs Vendedor). */
class ChatsViewModel(
    private val getUserChats: GetUserChatsInputPort,
) : ViewModel() {

    var uiState by mutableStateOf(ChatsUiState())
        private set

    fun onTabSelected(tabIndex: Int) {
        uiState = uiState.copy(selectedTab = tabIndex)
    }

    /**
     * Escucha los chats hasta que se cancela. La llama la pantalla: al cerrarse ella,
     * se deja de escuchar y no se gastan datos.
     */
    suspend fun observeChats() = coroutineScope {
        val hasChats = uiState.buyerChats.isNotEmpty() || uiState.sellerChats.isNotEmpty()
        uiState = uiState.copy(isLoading = !hasChats, errorRes = null)
        // Sin conexión Firestore espera en silencio: pasado un rato, se avisa.
        val timeout = launch {
            delay(LOADING_TIMEOUT_MS)
            if (uiState.isLoading) showError()
        }
        try {
            getUserChats.execute().collect { chats ->
                uiState = uiState.copy(
                    isLoading = false,
                    buyerChats = chats.buying,
                    sellerChats = chats.selling,
                    errorRes = null,
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            showError()
        } finally {
            timeout.cancel()
        }
    }

    private fun showError() {
        uiState = uiState.copy(isLoading = false, errorRes = R.string.chats_error)
    }

    private companion object {
        const val LOADING_TIMEOUT_MS = 10_000L
    }
}
