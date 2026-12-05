package com.ulpgc.proyectopamn.application.usecase

import com.ulpgc.proyectopamn.domain.model.IncomingMessage
import com.ulpgc.proyectopamn.domain.ports.input.ReceiveIncomingMessageInputPort
import com.ulpgc.proyectopamn.domain.ports.output.IncomingMessageObserver
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Sujeto del patrón Observer: recibe cada mensaje nuevo y se lo pasa a todos sus observadores.
 *
 * Lista "copy on write" porque el push llega en otro hilo: así se puede recorrer
 * mientras alguien se apunta o se borra, sin errores.
 */
class IncomingMessagePublisher : ReceiveIncomingMessageInputPort {

    private val observers = CopyOnWriteArrayList<IncomingMessageObserver>()

    fun subscribe(observer: IncomingMessageObserver) {
        observers.addIfAbsent(observer)
    }

    fun unsubscribe(observer: IncomingMessageObserver) {
        observers.remove(observer)
    }

    override fun receive(message: IncomingMessage) {
        observers.forEach { it.onIncomingMessage(message) }
    }
}
