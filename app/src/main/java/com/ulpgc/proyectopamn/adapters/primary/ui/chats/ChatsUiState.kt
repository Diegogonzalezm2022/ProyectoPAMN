package com.ulpgc.proyectopamn.adapters.primary.ui.chats

import com.ulpgc.proyectopamn.domain.model.Chat

/**
 * Estado del listado de chats con dos secciones (Comprando y Vendiendo).
 */
data class ChatsUiState(
    val selectedTab: Int = 0, // 0: Comprando, 1: Vendiendo
    val isLoading: Boolean = true,
    val buyerChats: List<Chat> = emptyList(),
    val sellerChats: List<Chat> = emptyList(),
    val errorRes: Int? = null,
)
