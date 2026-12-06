package com.ulpgc.proyectopamn.domain.ports.input

import com.ulpgc.proyectopamn.domain.model.IncomingMessage

/** Por aquí entra a la app cada push de mensaje nuevo. */
interface ReceiveIncomingMessageInputPort {
    fun receive(message: IncomingMessage)
}
