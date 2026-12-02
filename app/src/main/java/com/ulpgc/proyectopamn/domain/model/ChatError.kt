package com.ulpgc.proyectopamn.domain.model

/** Motivos por los que puede fallar una operación de chat. La UI decide qué texto enseñar. */
sealed class ChatError : Exception() {
    data object NotLoggedIn : ChatError()
    data object NotFound : ChatError()
    /** Quien lo intenta no es ni el comprador ni el vendedor de ese chat. */
    data object NotParticipant : ChatError()
    /** Se intenta abrir un chat con uno mismo. */
    data object OwnProduct : ChatError()
    data object EmptyMessage : ChatError()
    data object InvalidPrice : ChatError()
    /** Solo el vendedor puede hacer ofertas. */
    data object NotSeller : ChatError()
    /** Solo el comprador puede contestar ofertas. */
    data object NotBuyer : ChatError()
    /** La oferta ya se contestó o la sustituyó otra más nueva. */
    data object OfferClosed : ChatError()
}
