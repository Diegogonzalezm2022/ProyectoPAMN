package com.ulpgc.proyectopamn.domain.ports.output

import com.ulpgc.proyectopamn.domain.model.IncomingMessage

/**
 * Observador del patrón Observer: quiere enterarse de cada mensaje que llega.
 *
 * El que avisa ([com.ulpgc.proyectopamn.application.usecase.IncomingMessagePublisher])
 * no sabe quién escucha ni qué hace cada uno con el aviso. Para reaccionar de otra forma
 * (un contador de no leídos, un sonido...) basta con un observador nuevo: principio O de SOLID.
 */
fun interface IncomingMessageObserver {
    fun onIncomingMessage(message: IncomingMessage)
}
