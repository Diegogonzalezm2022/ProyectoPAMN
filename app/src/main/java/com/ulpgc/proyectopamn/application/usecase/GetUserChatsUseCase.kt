package com.ulpgc.proyectopamn.application.usecase

import com.ulpgc.proyectopamn.domain.model.Chat
import com.ulpgc.proyectopamn.domain.model.ProductError
import com.ulpgc.proyectopamn.domain.ports.input.GetUserChatsInputPort
import com.ulpgc.proyectopamn.domain.ports.output.AuthOutputPort
import com.ulpgc.proyectopamn.domain.ports.output.ChatOutputPort

/** Caso de uso para recuperar los chats del usuario diferenciando comprador y vendedor. */
class GetUserChatsUseCase(
    private val authOutputPort: AuthOutputPort,
    private val chatOutputPort: ChatOutputPort,
) : GetUserChatsInputPort {

    override suspend fun getBuyerChats(): Result<List<Chat>> = runCatching {
        val user = authOutputPort.getCurrentUser() ?: throw ProductError.NotLoggedIn
        chatOutputPort.getBuyerChats(user.id)
    }

    override suspend fun getSellerChats(): Result<List<Chat>> = runCatching {
        val user = authOutputPort.getCurrentUser() ?: throw ProductError.NotLoggedIn
        chatOutputPort.getSellerChats(user.id)
    }
}
