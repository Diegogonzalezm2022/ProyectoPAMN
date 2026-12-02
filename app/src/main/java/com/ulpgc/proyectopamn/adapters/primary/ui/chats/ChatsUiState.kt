package com.ulpgc.proyectopamn.adapters.primary.ui.chats

import androidx.annotation.StringRes
import com.ulpgc.proyectopamn.domain.model.ChatPreview

/**
 * Estado del listado de chats con dos secciones (Comprando y Vendiendo).
 */
data class ChatsUiState(
    val selectedTab: Int = 0, // 0: Comprando, 1: Vendiendo
    val isLoading: Boolean = true,
    val buyerChats: List<ChatPreview> = emptyList(),
    val sellerChats: List<ChatPreview> = emptyList(),
    @StringRes val errorRes: Int? = null,
)
