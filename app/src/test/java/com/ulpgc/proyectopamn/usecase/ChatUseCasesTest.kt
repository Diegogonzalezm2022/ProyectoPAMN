package com.ulpgc.proyectopamn.usecase

import com.ulpgc.proyectopamn.adapters.secondary.persistence.mock.InMemoryAuthGateway
import com.ulpgc.proyectopamn.adapters.secondary.persistence.mock.InMemoryChatRepository
import com.ulpgc.proyectopamn.adapters.secondary.persistence.mock.InMemoryProductRepository
import com.ulpgc.proyectopamn.application.usecase.ChatAccess
import com.ulpgc.proyectopamn.application.usecase.CreateProductUseCase
import com.ulpgc.proyectopamn.application.usecase.GetOrCreateChatUseCase
import com.ulpgc.proyectopamn.application.usecase.GetUserChatsUseCase
import com.ulpgc.proyectopamn.application.usecase.SendMessageUseCase
import com.ulpgc.proyectopamn.domain.model.ChatError
import com.ulpgc.proyectopamn.domain.model.ProductTag
import com.ulpgc.proyectopamn.domain.model.UserProfile
import com.ulpgc.proyectopamn.domain.ports.output.UserProfileOutputPort
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ChatUseCasesTest {

    private lateinit var authGateway: InMemoryAuthGateway
    private lateinit var chatRepository: InMemoryChatRepository
    private lateinit var productRepository: InMemoryProductRepository
    private lateinit var createProductUseCase: CreateProductUseCase
    private lateinit var getOrCreateChatUseCase: GetOrCreateChatUseCase
    private lateinit var sendMessageUseCase: SendMessageUseCase
    private lateinit var getUserChatsUseCase: GetUserChatsUseCase
    private lateinit var chatAccess: ChatAccess

    private val userProfileOutputPort = object : UserProfileOutputPort {
        override suspend fun findById(userId: String): UserProfile? = null
    }

    @Before
    fun setUp() {
        authGateway = InMemoryAuthGateway()
        chatRepository = InMemoryChatRepository()
        productRepository = InMemoryProductRepository()
        chatAccess = ChatAccess(authGateway, chatRepository)
        createProductUseCase = CreateProductUseCase(authGateway, productRepository)
        getOrCreateChatUseCase = GetOrCreateChatUseCase(authGateway, chatRepository, productRepository)
        sendMessageUseCase = SendMessageUseCase(chatAccess, chatRepository)
        getUserChatsUseCase = GetUserChatsUseCase(authGateway, chatRepository, userProfileOutputPort)
    }

    @Test
    fun `chat lifecycle test`() = runTest {
        val seller = UserProfile(id = "seller_id", username = "Vendedor", email = "seller@test.com")
        val buyer = UserProfile(id = "buyer_id", username = "Comprador", email = "buyer@test.com")

        // 1. Vendedor crea un producto
        authGateway.register(seller, "123456")
        val product = createProductUseCase.execute("Consola PS5", "Nueva", 45000L, listOf(ProductTag.ELECTRONICS), emptyList()).getOrThrow()

        // 2. Comprador inicia chat
        authGateway.register(buyer, "123456")
        val chat = getOrCreateChatUseCase.execute(product).getOrThrow()
        assertEquals(product.id, chat.productId)
        assertEquals(buyer.id, chat.buyerId)
        assertEquals(seller.id, chat.sellerId)

        // 3. Comprador envía un mensaje
        val sendResult = sendMessageUseCase.execute(chat.id, "Hola, ¿sigue disponible?")
        assertTrue(sendResult.isSuccess)

        val messages = chatRepository.observeMessages(chat.id).first()
        assertEquals(1, messages.size)
        assertEquals("Hola, ¿sigue disponible?", messages.first().text)

        // 4. Vendedor inicia sesión y ve sus chats como vendedor
        authGateway.loginWithEmail(seller.email, "123456")
        val userChats = getUserChatsUseCase.execute().first()
        assertEquals(1, userChats.selling.size)
        assertEquals(chat.id, userChats.selling.first().chat.id)
    }

    @Test
    fun `send message fails when text is empty`() = runTest {
        val seller = UserProfile(id = "seller_id", username = "Vendedor", email = "seller@test.com")
        val buyer = UserProfile(id = "buyer_id", username = "Comprador", email = "buyer@test.com")

        authGateway.register(seller, "123456")
        val product = createProductUseCase.execute("Consola PS5", "Nueva", 45000L, listOf(ProductTag.ELECTRONICS), emptyList()).getOrThrow()

        authGateway.register(buyer, "123456")
        val chat = getOrCreateChatUseCase.execute(product).getOrThrow()

        val emptyResult = sendMessageUseCase.execute(chat.id, "   ")
        assertTrue(emptyResult.isFailure)
        assertEquals(ChatError.EmptyMessage, emptyResult.exceptionOrNull())
    }
}
