package com.ulpgc.proyectopamn.repository

import com.ulpgc.proyectopamn.adapters.secondary.persistence.mock.InMemoryChatRepository
import com.ulpgc.proyectopamn.domain.model.ChatError
import com.ulpgc.proyectopamn.domain.model.ChatMessage
import com.ulpgc.proyectopamn.domain.model.ChatStatus
import com.ulpgc.proyectopamn.domain.model.OfferStatus
import com.ulpgc.proyectopamn.domain.model.PriceOffer
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class InMemoryChatRepositoryTest {

    private lateinit var repository: InMemoryChatRepository

    @Before
    fun setUp() {
        repository = InMemoryChatRepository()
    }

    @Test
    fun `getOrCreateChat creates new chat and reuses existing`() = runTest {
        val chat1 = repository.getOrCreateChat("prod1", "Bicicleta", "img1", "seller1", "buyer1")
        assertNotNull(chat1)
        assertEquals("prod1_buyer1", chat1.id)
        assertEquals("seller1", chat1.sellerId)
        assertEquals("buyer1", chat1.buyerId)

        val chat2 = repository.getOrCreateChat("prod1", "Bicicleta", "img1", "seller1", "buyer1")
        assertEquals(chat1, chat2)
    }

    @Test
    fun `sendMessage appends message and updates chat summary`() = runTest {
        val chat = repository.getOrCreateChat("prod1", "Bicicleta", null, "seller1", "buyer1")

        val message = ChatMessage(chatId = chat.id, senderId = "buyer1", text = "Hola!")
        repository.sendMessage(message)

        val messages = repository.observeMessages(chat.id).first()
        assertEquals(1, messages.size)
        assertEquals("Hola!", messages.first().text)

        val updatedChat = repository.getChatById(chat.id)
        assertNotNull(updatedChat)
        assertEquals("Hola!", updatedChat?.lastMessage)
        assertEquals("buyer1", updatedChat?.lastSenderId)
        assertTrue((updatedChat?.lastMessageTimestamp ?: 0) > 0)
    }

    @Test
    fun `answerOffer updates offer status`() = runTest {
        val chat = repository.getOrCreateChat("prod1", "Bicicleta", null, "seller1", "buyer1")
        val offerMessage = ChatMessage(
            chatId = chat.id,
            senderId = "buyer1",
            text = "Oferta",
            offer = PriceOffer(priceInCents = 8000L, status = OfferStatus.PENDING)
        )
        repository.sendMessage(offerMessage)

        val messages = repository.observeMessages(chat.id).first()
        val savedOfferMsg = messages.first()

        repository.answerOffer(chat.id, savedOfferMsg.id, OfferStatus.ACCEPTED)

        val updatedMessages = repository.observeMessages(chat.id).first()
        assertEquals(OfferStatus.ACCEPTED, updatedMessages.first().offer?.status)
    }

    @Test
    fun `answerOffer fails when offer is already closed`() = runTest {
        val chat = repository.getOrCreateChat("prod1", "Bicicleta", null, "seller1", "buyer1")
        val offerMessage = ChatMessage(
            chatId = chat.id,
            senderId = "buyer1",
            text = "Oferta",
            offer = PriceOffer(priceInCents = 8000L, status = OfferStatus.ACCEPTED)
        )
        repository.sendMessage(offerMessage)

        val messages = repository.observeMessages(chat.id).first()
        val savedOfferMsg = messages.first()

        try {
            repository.answerOffer(chat.id, savedOfferMsg.id, OfferStatus.REJECTED)
            assertTrue("Should have thrown OfferClosed error", false)
        } catch (e: Throwable) {
            assertEquals(ChatError.OfferClosed, e)
        }
    }

    @Test
    fun `updateStatuses modifies status of multiple chats`() = runTest {
        val chat1 = repository.getOrCreateChat("p1", "Bici", null, "seller1", "buyer1")
        val chat2 = repository.getOrCreateChat("p2", "Moto", null, "seller1", "buyer2")

        repository.updateStatuses(mapOf(chat1.id to ChatStatus.SALE_IN_PROGRESS, chat2.id to ChatStatus.PRODUCT_SOLD))

        val updated1 = repository.getChatById(chat1.id)
        val updated2 = repository.getChatById(chat2.id)

        assertEquals(ChatStatus.SALE_IN_PROGRESS, updated1?.status)
        assertEquals(ChatStatus.PRODUCT_SOLD, updated2?.status)
    }
}
