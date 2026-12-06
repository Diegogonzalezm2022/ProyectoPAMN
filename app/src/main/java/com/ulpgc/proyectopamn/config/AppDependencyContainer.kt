package com.ulpgc.proyectopamn.config

import android.content.Context
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ulpgc.proyectopamn.adapters.primary.ui.auth.AuthViewModel
import com.ulpgc.proyectopamn.adapters.primary.ui.chats.ChatConversationViewModel
import com.ulpgc.proyectopamn.adapters.primary.ui.chats.ChatsViewModel
import com.ulpgc.proyectopamn.adapters.primary.ui.detail.ProductDetailViewModel
import com.ulpgc.proyectopamn.adapters.primary.ui.editor.ProductEditorViewModel
import com.ulpgc.proyectopamn.adapters.primary.ui.favorites.FavoritesViewModel
import com.ulpgc.proyectopamn.adapters.primary.ui.home.HomeViewModel
import com.ulpgc.proyectopamn.adapters.primary.ui.myproducts.MyProductsViewModel
import com.ulpgc.proyectopamn.adapters.secondary.device.AndroidMessageNotificationAdapter
import com.ulpgc.proyectopamn.adapters.secondary.network.firebase.FirebaseAuthAdapter
import com.ulpgc.proyectopamn.adapters.secondary.network.firebase.FirebasePushTokenAdapter
import com.ulpgc.proyectopamn.adapters.secondary.network.firebase.FirestoreChatAdapter
import com.ulpgc.proyectopamn.adapters.secondary.network.firebase.FirestoreFavoriteAdapter
import com.ulpgc.proyectopamn.adapters.secondary.network.firebase.FirestoreProductAdapter
import com.ulpgc.proyectopamn.adapters.secondary.network.firebase.FirestoreUserProfileAdapter
import com.ulpgc.proyectopamn.adapters.secondary.persistence.mock.InMemoryAuthGateway
import com.ulpgc.proyectopamn.adapters.secondary.persistence.mock.InMemoryChatRepository
import com.ulpgc.proyectopamn.adapters.secondary.persistence.mock.InMemoryFavoriteRepository
import com.ulpgc.proyectopamn.adapters.secondary.persistence.mock.InMemoryProductRepository
import com.ulpgc.proyectopamn.adapters.secondary.persistence.mock.InMemoryPushTokenRepository
import com.ulpgc.proyectopamn.adapters.secondary.persistence.mock.InMemoryUserProfileRepository
import com.ulpgc.proyectopamn.application.usecase.AuthUseCase
import com.ulpgc.proyectopamn.application.usecase.AnswerOfferUseCase
import com.ulpgc.proyectopamn.application.usecase.ChatAccess
import com.ulpgc.proyectopamn.application.usecase.CompleteSaleUseCase
import com.ulpgc.proyectopamn.application.usecase.ConfirmSaleUseCase
import com.ulpgc.proyectopamn.application.usecase.SendOfferUseCase
import com.ulpgc.proyectopamn.application.usecase.SendPhotoUseCase
import com.ulpgc.proyectopamn.application.usecase.CheckFavoriteUseCase
import com.ulpgc.proyectopamn.application.usecase.CreateProductUseCase
import com.ulpgc.proyectopamn.application.usecase.GetChatMessagesUseCase
import com.ulpgc.proyectopamn.application.usecase.GetFavoritesUseCase
import com.ulpgc.proyectopamn.application.usecase.GetHomeProductsUseCase
import com.ulpgc.proyectopamn.application.usecase.GetMyProductsUseCase
import com.ulpgc.proyectopamn.application.usecase.GetOrCreateChatUseCase
import com.ulpgc.proyectopamn.application.usecase.GetUserChatsUseCase
import com.ulpgc.proyectopamn.application.usecase.IncomingMessagePublisher
import com.ulpgc.proyectopamn.application.usecase.NotifyIncomingMessageUseCase
import com.ulpgc.proyectopamn.application.usecase.RegisterDeviceUseCase
import com.ulpgc.proyectopamn.application.usecase.LoginUseCase
import com.ulpgc.proyectopamn.application.usecase.RegisterUseCase
import com.ulpgc.proyectopamn.application.usecase.SendMessageUseCase
import com.ulpgc.proyectopamn.application.usecase.SetFavoriteUseCase
import com.ulpgc.proyectopamn.application.usecase.UpdateProductUseCase
import com.ulpgc.proyectopamn.domain.model.Product
import com.ulpgc.proyectopamn.domain.ports.input.ActiveChatInputPort
import com.ulpgc.proyectopamn.domain.ports.input.AuthInputPort
import com.ulpgc.proyectopamn.domain.ports.input.CompleteSaleInputPort
import com.ulpgc.proyectopamn.domain.ports.input.ConfirmSaleInputPort
import com.ulpgc.proyectopamn.domain.ports.input.ReceiveIncomingMessageInputPort
import com.ulpgc.proyectopamn.domain.ports.input.RegisterDeviceInputPort
import com.ulpgc.proyectopamn.domain.ports.input.AnswerOfferInputPort
import com.ulpgc.proyectopamn.domain.ports.input.SendOfferInputPort
import com.ulpgc.proyectopamn.domain.ports.input.SendPhotoInputPort
import com.ulpgc.proyectopamn.domain.ports.input.CheckFavoriteInputPort
import com.ulpgc.proyectopamn.domain.ports.input.CreateProductInputPort
import com.ulpgc.proyectopamn.domain.ports.input.GetChatMessagesInputPort
import com.ulpgc.proyectopamn.domain.ports.input.GetFavoritesInputPort
import com.ulpgc.proyectopamn.domain.ports.input.GetHomeProductsInputPort
import com.ulpgc.proyectopamn.domain.ports.input.GetMyProductsInputPort
import com.ulpgc.proyectopamn.domain.ports.input.GetOrCreateChatInputPort
import com.ulpgc.proyectopamn.domain.ports.input.GetUserChatsInputPort
import com.ulpgc.proyectopamn.domain.ports.input.SendMessageInputPort
import com.ulpgc.proyectopamn.domain.ports.input.SetFavoriteInputPort
import com.ulpgc.proyectopamn.domain.ports.input.UpdateProductInputPort
import com.ulpgc.proyectopamn.domain.ports.output.AuthOutputPort
import com.ulpgc.proyectopamn.domain.ports.output.ChatOutputPort
import com.ulpgc.proyectopamn.domain.ports.output.FavoriteOutputPort
import com.ulpgc.proyectopamn.domain.ports.output.ProductOutputPort
import com.ulpgc.proyectopamn.domain.ports.output.PushTokenOutputPort
import com.ulpgc.proyectopamn.domain.ports.output.UserProfileOutputPort

/**
 * Punto de Ensamblado / Contenedor de Dependencias (Composition Root)
 *
 * Instancia y conecta los adaptadores concretos con los casos de uso y puertos.
 */
object AppDependencyContainer {

    private var authOutputPortInstance: AuthOutputPort? = null
    private var authInputPortInstance: AuthInputPort? = null

    /**
     * Obtiene el puerto de entrada para la autenticación y gestión de usuarios.
     * Utiliza [FirebaseAuthAdapter] (con respaldo en memoria interno si no hay google-services.json).
     */
    fun getAuthInputPort(context: Context, useMock: Boolean = false): AuthInputPort {
        val currentInstance = authInputPortInstance
        if (currentInstance != null) return currentInstance

        val newUseCase = AuthUseCase(
            getAuthOutputPort(context, useMock),
            getProductOutputPort(useMock),
            getPushTokenOutputPort(useMock),
        )
        authInputPortInstance = newUseCase
        return newUseCase
    }

    /**
     * Puerto de salida de autenticación: Firebase o memoria para probar.
     * Una sola instancia para toda la app, compartida por todos los casos de uso
     * que necesitan saber quién tiene la sesión iniciada.
     */
    private fun getAuthOutputPort(context: Context, useMock: Boolean): AuthOutputPort =
        authOutputPortInstance ?: if (useMock) {
            InMemoryAuthGateway()
        } else {
            FirebaseAuthAdapter(context.applicationContext)
        }.also {
            authOutputPortInstance = it
        }

    /**
     * Caso de uso "ver mis productos". Es barato de crear (no guarda estado),
     * así que no hace falta guardarlo: lo importante es que los puertos de salida sí son únicos.
     */
    fun getMyProductsInputPort(context: Context, useMock: Boolean = false): GetMyProductsInputPort =
        GetMyProductsUseCase(getAuthOutputPort(context, useMock), getProductOutputPort(useMock))

    private var productOutputPortInstance: ProductOutputPort? = null

    /**
     * Puerto de salida de productos: Firestore (colección `products`) o memoria para probar.
     * Una sola instancia para toda la app.
     */
    private fun getProductOutputPort(useMock: Boolean): ProductOutputPort =
        productOutputPortInstance ?: if (useMock) {
            InMemoryProductRepository()
        } else {
            FirestoreProductAdapter()
        }.also {
            productOutputPortInstance = it
        }

    /** Caso de uso "productos de otros para el Home". */
    fun getHomeProductsInputPort(context: Context, useMock: Boolean = false): GetHomeProductsInputPort =
        GetHomeProductsUseCase(getAuthOutputPort(context, useMock), getProductOutputPort(useMock))

    /** Fábrica para HomeViewModel. */
    fun getHomeViewModelFactory(context: Context) = viewModelFactory {
        initializer {
            HomeViewModel(getHomeProductsInputPort(context))
        }
    }

    private var favoriteOutputPortInstance: FavoriteOutputPort? = null

    /** Puerto de salida de favoritos: Firestore (`users/{id}/favorites`) o memoria para probar. */
    private fun getFavoriteOutputPort(useMock: Boolean): FavoriteOutputPort =
        favoriteOutputPortInstance ?: if (useMock) {
            InMemoryFavoriteRepository()
        } else {
            FirestoreFavoriteAdapter()
        }.also {
            favoriteOutputPortInstance = it
        }

    private var chatOutputPortInstance: ChatOutputPort? = null

    /** Puerto de salida de chats: Firestore (colección `chats`) o memoria para probar. */
    private fun getChatOutputPort(useMock: Boolean): ChatOutputPort =
        chatOutputPortInstance ?: if (useMock) {
            InMemoryChatRepository()
        } else {
            FirestoreChatAdapter()
        }.also {
            chatOutputPortInstance = it
        }

    private var userProfileOutputPortInstance: UserProfileOutputPort? = null

    /** Puerto de salida para leer el perfil (nombre y foto) de otra persona. */
    private fun getUserProfileOutputPort(useMock: Boolean): UserProfileOutputPort =
        userProfileOutputPortInstance ?: if (useMock) {
            InMemoryUserProfileRepository()
        } else {
            FirestoreUserProfileAdapter()
        }.also {
            userProfileOutputPortInstance = it
        }

    /** Comprobación común: solo el comprador y el vendedor entran en un chat. */
    private fun getChatAccess(context: Context, useMock: Boolean): ChatAccess =
        ChatAccess(getAuthOutputPort(context, useMock), getChatOutputPort(useMock))

    /** Caso de uso "abrir el chat de un producto". */
    fun getGetOrCreateChatInputPort(context: Context, useMock: Boolean = false): GetOrCreateChatInputPort =
        GetOrCreateChatUseCase(
            getAuthOutputPort(context, useMock),
            getChatOutputPort(useMock),
            getProductOutputPort(useMock),
        )

    /** Caso de uso "ver mis chats". */
    fun getGetUserChatsInputPort(context: Context, useMock: Boolean = false): GetUserChatsInputPort =
        GetUserChatsUseCase(
            getAuthOutputPort(context, useMock),
            getChatOutputPort(useMock),
            getUserProfileOutputPort(useMock),
        )

    /** Caso de uso "ver una conversación". */
    fun getGetChatMessagesInputPort(context: Context, useMock: Boolean = false): GetChatMessagesInputPort =
        GetChatMessagesUseCase(
            getChatAccess(context, useMock),
            getChatOutputPort(useMock),
            getUserProfileOutputPort(useMock),
        )

    /** Caso de uso "enviar texto". */
    fun getSendMessageInputPort(context: Context, useMock: Boolean = false): SendMessageInputPort =
        SendMessageUseCase(getChatAccess(context, useMock), getChatOutputPort(useMock))

    /** Caso de uso "enviar foto". */
    fun getSendPhotoInputPort(context: Context, useMock: Boolean = false): SendPhotoInputPort =
        SendPhotoUseCase(getChatAccess(context, useMock), getChatOutputPort(useMock))

    /** Caso de uso "hacer una oferta". */
    fun getSendOfferInputPort(context: Context, useMock: Boolean = false): SendOfferInputPort =
        SendOfferUseCase(getChatAccess(context, useMock), getChatOutputPort(useMock))

    /** Caso de uso "aceptar o rechazar una oferta". */
    fun getAnswerOfferInputPort(context: Context, useMock: Boolean = false): AnswerOfferInputPort =
        AnswerOfferUseCase(getChatAccess(context, useMock), getChatOutputPort(useMock))

    // --- Avisos de mensajes nuevos (push + patrón Observer) ---

    private var pushTokenOutputPortInstance: PushTokenOutputPort? = null

    /** Dónde se guardan los tokens push de cada usuario. */
    private fun getPushTokenOutputPort(useMock: Boolean): PushTokenOutputPort =
        pushTokenOutputPortInstance ?: if (useMock) {
            InMemoryPushTokenRepository()
        } else {
            FirebasePushTokenAdapter()
        }.also {
            pushTokenOutputPortInstance = it
        }

    /** Caso de uso "apuntar este móvil para recibir avisos". */
    fun getRegisterDeviceInputPort(context: Context, useMock: Boolean = false): RegisterDeviceInputPort =
        RegisterDeviceUseCase(getAuthOutputPort(context, useMock), getPushTokenOutputPort(useMock))

    private var notifyIncomingMessageInstance: NotifyIncomingMessageUseCase? = null
    private var incomingMessagePublisherInstance: IncomingMessagePublisher? = null

    /**
     * Observador que enseña la notificación. Único: guarda qué chat está en pantalla.
     * `@Synchronized` porque el push llega en otro hilo y no debe crearse dos veces.
     */
    @Synchronized
    private fun getNotifyIncomingMessage(context: Context): NotifyIncomingMessageUseCase =
        notifyIncomingMessageInstance
            ?: NotifyIncomingMessageUseCase(AndroidMessageNotificationAdapter(context))
                .also { notifyIncomingMessageInstance = it }

    /** Sujeto del patrón Observer. Aquí se apuntan los observadores, en un solo sitio. */
    @Synchronized
    fun getReceiveIncomingMessageInputPort(context: Context): ReceiveIncomingMessageInputPort =
        incomingMessagePublisherInstance
            ?: IncomingMessagePublisher().apply {
                subscribe(getNotifyIncomingMessage(context))
            }.also { incomingMessagePublisherInstance = it }

    /** La conversación avisa de qué chat se ve, para no notificar ese. */
    fun getActiveChatInputPort(context: Context): ActiveChatInputPort = getNotifyIncomingMessage(context)

    /** Caso de uso "el vendedor confirma la venta" (y si quita el producto de la venta). */
    fun getConfirmSaleInputPort(context: Context, useMock: Boolean = false): ConfirmSaleInputPort =
        ConfirmSaleUseCase(getChatAccess(context, useMock), getChatOutputPort(useMock), getProductOutputPort(useMock))

    /** Caso de uso "venta finalizada": cierra el chat. */
    fun getCompleteSaleInputPort(context: Context, useMock: Boolean = false): CompleteSaleInputPort =
        CompleteSaleUseCase(getChatAccess(context, useMock), getChatOutputPort(useMock))

    /** Fábrica para ChatsViewModel. */
    fun getChatsViewModelFactory(context: Context) = viewModelFactory {
        initializer {
            ChatsViewModel(getGetUserChatsInputPort(context))
        }
    }

    /** Fábrica para la conversación: el ViewModel nace sabiendo de qué chat es. */
    fun getChatConversationViewModelFactory(context: Context, chatId: String) = viewModelFactory {
        initializer {
            ChatConversationViewModel(
                chatId = chatId,
                getChatMessages = getGetChatMessagesInputPort(context),
                sendMessage = getSendMessageInputPort(context),
                sendPhoto = getSendPhotoInputPort(context),
                sendOffer = getSendOfferInputPort(context),
                answerOffer = getAnswerOfferInputPort(context),
                activeChat = getActiveChatInputPort(context),
                confirmSale = getConfirmSaleInputPort(context),
                completeSale = getCompleteSaleInputPort(context),
            )
        }
    }

    /** Caso de uso "¿es favorito?". */
    fun getCheckFavoriteInputPort(context: Context, useMock: Boolean = false): CheckFavoriteInputPort =
        CheckFavoriteUseCase(getAuthOutputPort(context, useMock), getFavoriteOutputPort(useMock))

    /** Caso de uso "marcar / desmarcar favorito". */
    fun getSetFavoriteInputPort(context: Context, useMock: Boolean = false): SetFavoriteInputPort =
        SetFavoriteUseCase(getAuthOutputPort(context, useMock), getFavoriteOutputPort(useMock))

    /** Caso de uso "obtener lista de productos favoritos". */
    fun getGetFavoritesInputPort(context: Context, useMock: Boolean = false): GetFavoritesInputPort =
        GetFavoritesUseCase(
            getAuthOutputPort(context, useMock),
            getFavoriteOutputPort(useMock),
            getProductOutputPort(useMock)
        )

    /** Fábrica para FavoritesViewModel. */
    fun getFavoritesViewModelFactory(context: Context) = viewModelFactory {
        initializer {
            FavoritesViewModel(
                getFavorites = getGetFavoritesInputPort(context),
                setFavorite = getSetFavoriteInputPort(context),
            )
        }
    }

    /** Fábrica para el detalle: el ViewModel nace sabiendo de qué producto es. */
    fun getProductDetailViewModelFactory(context: Context, product: Product) = viewModelFactory {
        initializer {
            ProductDetailViewModel(
                product = product,
                checkFavorite = getCheckFavoriteInputPort(context),
                setFavorite = getSetFavoriteInputPort(context),
                openChat = getGetOrCreateChatInputPort(context),
            )
        }
    }

    /** Caso de uso "publicar un producto". */
    fun getCreateProductInputPort(context: Context, useMock: Boolean = false): CreateProductInputPort =
        CreateProductUseCase(getAuthOutputPort(context, useMock), getProductOutputPort(useMock))

    /** Caso de uso "editar uno de mis productos". */
    fun getUpdateProductInputPort(context: Context, useMock: Boolean = false): UpdateProductInputPort =
        UpdateProductUseCase(getAuthOutputPort(context, useMock), getProductOutputPort(useMock))

    /**
     * Fábrica para el editor. Recibe el producto a editar (o `null` para crear uno nuevo),
     * así el ViewModel nace ya con los datos rellenos.
     */
    fun getProductEditorViewModelFactory(context: Context, product: Product?) = viewModelFactory {
        initializer {
            ProductEditorViewModel(
                createProduct = getCreateProductInputPort(context),
                updateProduct = getUpdateProductInputPort(context),
                productToEdit = product,
            )
        }
    }

    /**
     * Fábrica para MyProductsViewModel. Android crea los ViewModels por su cuenta
     * (para que sobrevivan al girar la pantalla), así que hay que decirle cómo
     * construirlo y qué caso de uso pasarle.
     */
    fun getMyProductsViewModelFactory(context: Context) = viewModelFactory {
        initializer {
            MyProductsViewModel(getMyProductsInputPort(context))
        }
    }

    /**
     * Fábrica para AuthViewModel manteniendo compatibilidad.
     */
    fun getAuthViewModelFactory(context: Context) = viewModelFactory {
        initializer {
            val authPort = getAuthInputPort(context)
            AuthViewModel(
                login = LoginUseCase(authPort),
                register = RegisterUseCase(authPort)
            )
        }
    }
}
