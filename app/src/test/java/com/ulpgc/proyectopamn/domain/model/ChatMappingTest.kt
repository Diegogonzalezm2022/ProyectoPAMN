package com.ulpgc.proyectopamn.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChatMappingTest {

    @Test
    fun `chat domain model mapping and helper functions`() {
        val chat = Chat(
            id = "p1_buyer1",
            productId = "p1",
            productTitle = "Consola PS5",
            sellerId = "seller_id",
            buyerId = "buyer_id",
            lastMessage = "Hola",
            lastMessageTimestamp = 1700000000000L,
            lastSenderId = "buyer_id",
            status = ChatStatus.OPEN
        )

        assertTrue(chat.hasMessages)
        assertTrue(chat.isParticipant("seller_id"))
        assertTrue(chat.isParticipant("buyer_id"))
        assertEquals("seller_id", chat.otherParticipantId("buyer_id"))
        assertEquals("buyer_id", chat.otherParticipantId("seller_id"))
    }

    @Test
    fun `chat message type computation`() {
        val textMsg = ChatMessage(id = "m1", text = "Hola")
        assertEquals(MessageType.TEXT, textMsg.type)

        val photoMsg = ChatMessage(id = "m2", imageUrl = "https://img.jpg")
        assertEquals(MessageType.PHOTO, photoMsg.type)

        val offerMsg = ChatMessage(id = "m3", offer = PriceOffer(priceInCents = 10000L, status = OfferStatus.PENDING))
        assertEquals(MessageType.OFFER, offerMsg.type)
    }
}
