package com.ulpgc.proyectopamn.adapters.primary.ui.chats

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ulpgc.proyectopamn.R
import com.ulpgc.proyectopamn.domain.ports.input.GetUserChatsInputPort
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

    fun loadChats() {
        uiState = uiState.copy(isLoading = true, errorRes = null)
        viewModelScope.launch {
            val buyerResult = getUserChats.getBuyerChats()
            val sellerResult = getUserChats.getSellerChats()

            val buyerList = buyerResult.getOrDefault(emptyList())
            val sellerList = sellerResult.getOrDefault(emptyList())

            val hasError = buyerResult.isFailure && sellerResult.isFailure
            uiState = uiState.copy(
                isLoading = false,
                buyerChats = buyerList,
                sellerChats = sellerList,
                errorRes = if (hasError) R.string.home_error_generic else null
            )
        }
    }
}
