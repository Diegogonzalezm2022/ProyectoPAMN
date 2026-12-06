package com.ulpgc.proyectopamn.domain.ports.output

import com.ulpgc.proyectopamn.domain.model.IncomingMessage

/** Avisos del sistema (la barra de notificaciones). El dominio no sabe que es Android. */
interface MessageNotificationOutputPort {
    fun showNewMessage(message: IncomingMessage)

    /** Quita el aviso de un chat, por ejemplo al entrar en él. */
    fun dismiss(chatId: String)
}
