package com.ulpgc.proyectopamn

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.ulpgc.proyectopamn.adapters.primary.ui.auth.AuthScreen
import com.ulpgc.proyectopamn.adapters.primary.ui.chats.ChatConversationScreen
import com.ulpgc.proyectopamn.adapters.primary.ui.chats.ChatsScreen
import com.ulpgc.proyectopamn.adapters.primary.ui.components.NotificationPermissionRequest
import com.ulpgc.proyectopamn.adapters.primary.ui.detail.ProductDetailScreen
import com.ulpgc.proyectopamn.adapters.primary.ui.editor.ProductEditorScreen
import com.ulpgc.proyectopamn.adapters.primary.ui.favorites.FavoritesScreen
import com.ulpgc.proyectopamn.adapters.primary.ui.home.HomeScreen
import com.ulpgc.proyectopamn.adapters.primary.ui.myproducts.MyProductsScreen
import com.ulpgc.proyectopamn.adapters.primary.ui.user.UserProfileScreen
import com.ulpgc.proyectopamn.adapters.secondary.device.AndroidMessageNotificationAdapter
import com.ulpgc.proyectopamn.config.AppDependencyContainer
import com.ulpgc.proyectopamn.domain.model.Product
import com.ulpgc.proyectopamn.domain.model.UserProfile
import com.ulpgc.proyectopamn.ui.theme.ProyectoPAMNTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    /** Chat que hay que abrir porque se ha pulsado su notificación. */
    private var chatToOpen by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Solo la primera vez: al girar el móvil no hay que volver a abrir el chat.
        if (savedInstanceState == null) chatToOpen = intent.chatIdExtra()
        setContent {
            ProyectoPAMNTheme {
                MainRootScreen(
                    chatToOpen = chatToOpen,
                    onChatToOpenHandled = { chatToOpen = null },
                )
            }
        }
    }

    /** La app ya estaba abierta (`singleTop`) y se pulsa una notificación. */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.chatIdExtra()?.let { chatToOpen = it }
    }
}

private fun Intent.chatIdExtra(): String? =
    getStringExtra(AndroidMessageNotificationAdapter.EXTRA_CHAT_ID)

/**
 * Raíz de la app: si el usuario no tiene sesión iniciada, muestra [AuthScreen].
 * Si ya inició sesión, muestra [ProyectoPAMNApp].
 */
@Composable
fun MainRootScreen(
    chatToOpen: String? = null,
    onChatToOpenHandled: () -> Unit = {},
) {
    val context = LocalContext.current
    val authInputPort = remember { AppDependencyContainer.getAuthInputPort(context) }
    val registerDevice = remember { AppDependencyContainer.getRegisterDeviceInputPort(context) }
    var currentUser by remember { mutableStateOf<UserProfile?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        val user = authInputPort.getCurrentUser()
        currentUser = user
        isLoading = false
    }

    // Al entrar (o al abrir la app con sesión), este móvil se apunta para recibir los avisos.
    LaunchedEffect(currentUser?.id) {
        if (currentUser != null) registerDevice.registerDevice()
    }

    if (isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            val description = stringResource(R.string.app_loading)
            CircularProgressIndicator(modifier = Modifier.semantics { contentDescription = description })
        }
    } else if (currentUser == null) {
        AuthScreen(
            authInputPort = authInputPort,
            onAuthSuccess = { user ->
                currentUser = user
            }
        )
    } else {
        ProyectoPAMNApp(
            currentUser = currentUser!!,
            chatToOpen = chatToOpen,
            onChatToOpenHandled = onChatToOpenHandled,
            onLogout = { currentUser = null },
            onAccountDeleted = { currentUser = null },
            onProfileUpdated = { updatedUser -> currentUser = updatedUser }
        )
    }
}

@Composable
fun ProyectoPAMNApp(
    currentUser: UserProfile,
    chatToOpen: String?,
    onChatToOpenHandled: () -> Unit,
    onLogout: () -> Unit,
    onAccountDeleted: () -> Unit,
    onProfileUpdated: (UserProfile) -> Unit
) {
    val context = LocalContext.current
    val authInputPort = remember { AppDependencyContainer.getAuthInputPort(context) }
    var currentDestination by remember { mutableStateOf(AppDestinations.HOME) }
    // Si no es null, en la pestaña "Mis productos" se ve el editor en vez de la lista.
    var editorRequest by remember { mutableStateOf<EditorRequest?>(null) }
    // Si no es null, se ve el detalle de ese producto.
    var detailProduct by remember { mutableStateOf<Product?>(null) }
    // Si no es null, se ve la conversación de chat individual.
    var activeChatId by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Ir a la conversación desde el detalle de un producto.
    val openChat: (String) -> Unit = { chatId ->
        detailProduct = null
        activeChatId = chatId
        currentDestination = AppDestinations.CHATS
    }
    // Se ha pulsado una notificación: ir directo a ese chat.
    LaunchedEffect(chatToOpen) {
        val chatId = chatToOpen ?: return@LaunchedEffect
        openChat(chatId)
        onChatToOpenHandled()
    }
    NotificationPermissionRequest()

    // La conversación es la única pantalla sin footer.
    val isInConversation = currentDestination == AppDestinations.CHATS && activeChatId != null

    NavigationSuiteScaffold(
        layoutType = if (isInConversation) NavigationSuiteType.None
        else NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(currentWindowAdaptiveInfo()),
        navigationSuiteItems = {
            AppDestinations.entries.forEach {
                item(
                    icon = {
                        Icon(
                            painterResource(it.icon),
                            contentDescription = stringResource(it.label)
                        )
                    },
                    label = { Text(stringResource(it.label)) },
                    selected = it == currentDestination,
                    onClick = {
                        currentDestination = it
                        editorRequest = null
                        detailProduct = null
                        activeChatId = null
                    }
                )
            }
        }
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            snackbarHost = { SnackbarHost(snackbarHostState) },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    // Avisa de que este hueco ya está puesto: si no, el teclado lo sumaría otra vez.
                    .consumeWindowInsets(innerPadding)
            ) {
                when (currentDestination) {
                    AppDestinations.HOME -> {
                        val product = detailProduct
                        if (product == null) {
                            HomeScreen(
                                onProductClick = { detailProduct = it },
                            )
                        } else {
                            ProductDetailScreen(
                                product = product,
                                onBack = { detailProduct = null },
                                onChatOpened = openChat,
                            )
                        }
                    }
                    AppDestinations.FAVORITES -> {
                        val product = detailProduct
                        if (product != null) {
                            ProductDetailScreen(
                                product = product,
                                onBack = { detailProduct = null },
                                onChatOpened = openChat,
                            )
                        } else {
                            FavoritesScreen(
                                userId = currentUser.id,
                                onProductClick = { p -> detailProduct = p }
                            )
                        }
                    }
                    AppDestinations.CHATS -> {
                        val chatId = activeChatId
                        if (chatId != null) {
                            ChatConversationScreen(
                                userId = currentUser.id,
                                chatId = chatId,
                                onBack = { activeChatId = null }
                            )
                        } else {
                            ChatsScreen(
                                userId = currentUser.id,
                                onChatClick = { chat -> activeChatId = chat.id }
                            )
                        }
                    }
                    AppDestinations.MY_PRODUCTS -> {
                        val request = editorRequest
                        if (request == null) {
                            MyProductsScreen(
                                onAddClick = { editorRequest = EditorRequest(product = null) },
                                onProductClick = { product -> editorRequest = EditorRequest(product) },
                            )
                        } else {
                            ProductEditorScreen(
                                product = request.product,
                                viewModelKey = request.key,
                                onClose = { editorRequest = null },
                                onSaved = { messageRes ->
                                    editorRequest = null
                                    // Cierre del diálogo: confirmamos que se ha guardado.
                                    val message = context.getString(messageRes)
                                    scope.launch { snackbarHostState.showSnackbar(message) }
                                },
                            )
                        }
                    }
                    AppDestinations.PROFILE -> UserProfileScreen(
                        userProfile = currentUser,
                        authInputPort = authInputPort,
                        onLogout = onLogout,
                        onAccountDeleted = onAccountDeleted,
                        onProfileUpdated = onProfileUpdated
                    )
                }
            }
        }
    }
}

/**
 * Petición de abrir el editor: con un producto (editar) o sin él (crear).
 * La `key` es distinta cada vez para que el editor estrene ViewModel en cada apertura.
 */
private data class EditorRequest(
    val product: Product?,
    val key: String = "editor_${System.nanoTime()}",
)

enum class AppDestinations(
    @StringRes val label: Int,
    @DrawableRes val icon: Int,
) {
    HOME(R.string.nav_home, R.drawable.ic_home),
    FAVORITES(R.string.nav_favorites, R.drawable.ic_favorite),
    CHATS(R.string.nav_chats, R.drawable.ic_chat),
    MY_PRODUCTS(R.string.nav_my_products, R.drawable.ic_sell),
    PROFILE(R.string.nav_profile, R.drawable.ic_account_box),
}
