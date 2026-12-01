package com.ulpgc.proyectopamn.application.usecase

import com.ulpgc.proyectopamn.domain.model.ChatMessage
import com.ulpgc.proyectopamn.domain.model.ProductError
import com.ulpgc.proyectopamn.domain.ports.input.SendMessageInputPort
import com.ulpgc.proyectopamn.domain.ports.output.AuthOutputPort
import com.ulpgc.proyectopamn.domain.ports.output.ChatOutputPort

/** Caso de uso para enviar un nuevo mensaje dentro de un chat. */
class SendMessageUseCase(
    private val authOutputPort: AuthOutputPort,
    private val chatOutputPort: ChatOutputPort,
) : SendMessageInputPort {

    override suspend fun execute(chatId: String, text: String): Result<ChatMessage> = runCatching {
        val user = authOutputPort.getCurrentUser() ?: throw ProductError.NotLoggedIn
        require(text.isNotBlank()) { "El mensaje no puede estar vacío" }
        chatOutputPort.sendMessage(chatId, user.id, text)
    }
}
