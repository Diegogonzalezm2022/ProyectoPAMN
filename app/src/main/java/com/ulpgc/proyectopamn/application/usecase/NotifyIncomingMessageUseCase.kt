package com.ulpgc.proyectopamn.application.usecase

import com.ulpgc.proyectopamn.domain.model.IncomingMessage
import com.ulpgc.proyectopamn.domain.ports.input.ActiveChatInputPort
import com.ulpgc.proyectopamn.domain.ports.output.IncomingMessageObserver
import com.ulpgc.proyectopamn.domain.ports.output.MessageNotificationOutputPort

/**
 * Observador que enseña el aviso en la barra de notificaciones.
 *
 * Regla: si el usuario tiene ese chat delante, no se avisa (el mensaje ya sale en pantalla).
 */
class NotifyIncomingMessageUseCase(
    private val notifications: MessageNotificationOutputPort,
) : IncomingMessageObserver, ActiveChatInputPort {

    // El push llega en otro hilo: @Volatile hace que vea siempre el último valor.
    @Volatile
    private var visibleChatId: String? = null

    override fun onIncomingMessage(message: IncomingMessage) {
        if (message.chatId == visibleChatId) return
        notifications.showNewMessage(message)
    }

    override fun onChatVisible(chatId: String) {
        visibleChatId = chatId
        // Al entrar en el chat, su aviso ya sobra.
        notifications.dismiss(chatId)
    }

    override fun onChatHidden(chatId: String) {
        if (visibleChatId == chatId) visibleChatId = null
    }
}
