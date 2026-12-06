package com.ulpgc.proyectopamn.domain.ports.input

/**
 * La pantalla de conversación dice qué chat tiene delante, para no avisar
 * de un mensaje que el usuario ya está viendo (como WhatsApp).
 */
interface ActiveChatInputPort {
    fun onChatVisible(chatId: String)
    fun onChatHidden(chatId: String)
}
