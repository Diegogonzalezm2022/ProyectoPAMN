package com.ulpgc.proyectopamn.adapters.primary.ui.chats

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ulpgc.proyectopamn.R
import com.ulpgc.proyectopamn.adapters.primary.ui.components.EmptyScreen
import com.ulpgc.proyectopamn.adapters.primary.ui.components.ErrorScreen
import com.ulpgc.proyectopamn.adapters.primary.ui.components.LoadingScreen
import com.ulpgc.proyectopamn.adapters.primary.ui.components.UserAvatar
import com.ulpgc.proyectopamn.config.AppDependencyContainer
import com.ulpgc.proyectopamn.domain.model.Chat
import com.ulpgc.proyectopamn.domain.model.ChatMessage
import com.ulpgc.proyectopamn.domain.model.ChatStatus
import com.ulpgc.proyectopamn.domain.model.Conversation
import com.ulpgc.proyectopamn.domain.model.PriceOffer
import com.ulpgc.proyectopamn.domain.model.UserProfile
import com.ulpgc.proyectopamn.domain.model.openOffer
import com.ulpgc.proyectopamn.ui.theme.ProyectoPAMNTheme

/** Pantalla de conversación de un chat específico. Los mensajes llegan en tiempo real. */
@Composable
fun ChatConversationScreen(
    userId: String,
    chatId: String,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val viewModel: ChatConversationViewModel = viewModel(
        // Con el usuario en la clave: lo que escribió uno no le sale a otro en el mismo móvil.
        key = "chat_${userId}_$chatId",
        factory = AppDependencyContainer.getChatConversationViewModelFactory(context, chatId),
    )
    var attempt by remember { mutableIntStateOf(0) }
    LaunchedEffect(userId, chatId, attempt) {
        viewModel.observeMessages()
    }
    // Solo cuenta como "visible" mientras la app está delante: si se va a segundo plano, vuelven los avisos.
    LifecycleResumeEffect(viewModel) {
        viewModel.onScreenVisible()
        onPauseOrDispose { viewModel.onScreenHidden() }
    }

    ChatConversationContent(
        state = viewModel.uiState,
        onBack = onBack,
        onRetry = { attempt++ },
        onTextChanged = viewModel::onMessageTextChanged,
        onSend = viewModel::onSendMessage,
        onSendPhoto = viewModel::onSendPhoto,
        onSendOffer = viewModel::onSendOffer,
        onAnswerOffer = viewModel::onAnswerOffer,
        onConfirmSale = viewModel::onConfirmSale,
        onCompleteSale = viewModel::onCompleteSale,
    )
}

@Composable
fun ChatConversationContent(
    state: ChatConversationUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onTextChanged: (String) -> Unit,
    onSend: () -> Unit,
    onSendPhoto: (String) -> Unit,
    onSendOffer: (Long) -> Unit,
    onAnswerOffer: (messageId: String, accept: Boolean) -> Unit,
    onConfirmSale: (removeFromSale: Boolean) -> Unit,
    onCompleteSale: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val conversation = state.conversation
    var photoToSend by rememberSaveable { mutableStateOf<String?>(null) }
    var showOfferDialog by rememberSaveable { mutableStateOf(false) }
    // La oferta que se está contestando y si se acepta.
    var answering by remember { mutableStateOf<Pair<ChatMessage, Boolean>?>(null) }
    var showCompleteDialog by rememberSaveable { mutableStateOf(false) }
    // "Luego": se oculta el aviso de venta hasta la próxima vez que se entre en el chat.
    var saleDecisionPostponed by rememberSaveable(conversation?.chat?.pendingSaleOfferId) { mutableStateOf(false) }
    val status = conversation?.chat?.status ?: ChatStatus.OPEN
    val isSeller = conversation?.isSeller == true

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
    ) {
        ChatHeader(
            conversation = conversation,
            onBack = onBack,
            // Solo el vendedor, y solo con una venta en curso, ve "Venta finalizada".
            onCompleteSaleClick = if (isSeller && status == ChatStatus.SALE_IN_PROGRESS) {
                { showCompleteDialog = true }
            } else null,
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            when {
                conversation != null && conversation.messages.isEmpty() -> EmptyScreen(
                    icon = Icons.Outlined.ChatBubbleOutline,
                    titleRes = R.string.chat_empty_title,
                    messageRes = R.string.chat_empty_message,
                )
                conversation != null -> MessageList(
                    conversation = conversation,
                    isBusy = state.isBusy,
                    onAnswerClick = { message, accept -> answering = message to accept },
                )
                state.loadErrorRes != null -> ErrorScreen(state.loadErrorRes, onRetry)
                else -> LoadingScreen(R.string.chat_loading)
            }
        }

        // Se cortó la conexión con mensajes ya en pantalla: siguen ahí y se puede reintentar.
        if (conversation != null && state.loadErrorRes != null) {
            ErrorBanner(state.loadErrorRes, onRetry)
        }
        state.actionErrorRes?.let { ErrorBanner(it) }
        if (state.isSendingPhoto) {
            Text(
                text = stringResource(R.string.chat_photo_uploading),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite },
            )
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        if (conversation != null && status == ChatStatus.SALE_IN_PROGRESS) {
            StatusBanner(
                stringResource(
                    if (isSeller) R.string.chat_status_sale_in_progress_seller
                    else R.string.chat_status_sale_in_progress_buyer
                )
            )
        }
        if (conversation != null && !status.canSendMessages) {
            // Chat cerrado: en vez de la caja de texto, se explica por qué (no un botón que no hace nada).
            StatusBanner(
                stringResource(
                    if (status == ChatStatus.PRODUCT_SOLD) R.string.chat_status_product_sold
                    else R.string.chat_status_sale_completed
                )
            )
        } else if (conversation != null) {
            MessageInput(
                text = state.messageText,
                canMakeOffers = isSeller && status.canNegotiate,
                isBusy = state.isBusy,
                onTextChanged = onTextChanged,
                onSend = onSend,
                onPhotoPicked = { photoToSend = it },
                onOfferClick = { showOfferDialog = true },
            )
        }
    }

    photoToSend?.let { uri ->
        SendPhotoDialog(
            imageUri = uri,
            onConfirm = {
                photoToSend = null
                onSendPhoto(uri)
            },
            onDismiss = { photoToSend = null },
        )
    }
    if (showOfferDialog) {
        OfferDialog(
            onSend = {
                showOfferDialog = false
                onSendOffer(it)
            },
            onDismiss = { showOfferDialog = false },
        )
    }
    answering?.let { (message, accept) ->
        AnswerOfferDialog(
            priceInCents = message.offer?.priceInCents ?: 0L,
            accept = accept,
            onConfirm = {
                answering = null
                onAnswerOffer(message.id, accept)
            },
            onDismiss = { answering = null },
        )
    }
    if (conversation != null && isSeller && conversation.chat.isAwaitingSaleDecision &&
        !saleDecisionPostponed && !state.isBusy
    ) {
        SaleDecisionDialog(
            buyerName = otherUserName(conversation.otherUser),
            priceInCents = conversation.messages
                .find { it.id == conversation.chat.pendingSaleOfferId }?.offer?.priceInCents,
            onRemoveFromSale = { onConfirmSale(true) },
            onKeepSelling = { onConfirmSale(false) },
            onDismiss = { saleDecisionPostponed = true },
        )
    }
    if (showCompleteDialog) {
        CompleteSaleDialog(
            onConfirm = {
                showCompleteDialog = false
                onCompleteSale()
            },
            onDismiss = { showCompleteDialog = false },
        )
    }
}

/** Con quién hablo y sobre qué producto. */
@Composable
private fun ChatHeader(
    conversation: Conversation?,
    onBack: () -> Unit,
    onCompleteSaleClick: (() -> Unit)?,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
    ) {
        IconButton(onClick = onBack) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.detail_back),
            )
        }
        if (conversation != null) {
            UserAvatar(photoUrl = conversation.otherUser?.photoUrl, size = 40.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = otherUserName(conversation.otherUser),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    text = conversation.chat.productTitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (onCompleteSaleClick != null) {
            // Arriba a la derecha, como en otras apps: las opciones que no se usan a menudo.
            var menuOpen by remember { mutableStateOf(false) }
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Filled.MoreVert, contentDescription = stringResource(R.string.chat_more_options))
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.chat_complete_sale)) },
                        leadingIcon = { Icon(Icons.Outlined.CheckCircle, contentDescription = null) },
                        onClick = {
                            menuOpen = false
                            onCompleteSaleClick()
                        },
                    )
                }
            }
        }
    }
}

/** Información del estado del chat, siempre con texto (no solo con color). */
@Composable
private fun StatusBanner(text: String) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .semantics { liveRegion = LiveRegionMode.Polite },
        )
    }
}

@Composable
private fun MessageList(
    conversation: Conversation,
    isBusy: Boolean,
    onAnswerClick: (ChatMessage, accept: Boolean) -> Unit,
) {
    val messages = conversation.messages
    val openOfferId = messages.openOffer()?.id
    val me = stringResource(R.string.chat_me)
    val other = otherUserName(conversation.otherUser)

    // reverseLayout: la lista crece desde abajo. El último mensaje queda a la vista,
    // también cuando se abre el teclado.
    val listState = rememberLazyListState()
    LaunchedEffect(messages.lastOrNull()?.id) {
        listState.animateScrollToItem(0)
    }
    LazyColumn(
        state = listState,
        reverseLayout = true,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.Bottom),
    ) {
        items(messages.asReversed(), key = { it.id }) { message ->
            val isMine = message.senderId == conversation.currentUserId
            MessageBubble(
                message = message,
                isMine = isMine,
                senderName = if (isMine) me else other,
                isOpenOffer = message.id == openOfferId,
                canAnswer = !conversation.isSeller && conversation.chat.status.canNegotiate,
                isBusy = isBusy,
                onAnswerOffer = { accept -> onAnswerClick(message, accept) },
            )
        }
    }
}

@Composable
private fun ErrorBanner(messageRes: Int, onRetry: (() -> Unit)? = null) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Text(
                text = stringResource(messageRes),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .weight(1f)
                    .semantics { liveRegion = LiveRegionMode.Polite },
            )
            if (onRetry != null) {
                TextButton(onClick = onRetry) { Text(stringResource(R.string.retry)) }
            }
        }
    }
}

@Composable
private fun MessageInput(
    text: String,
    canMakeOffers: Boolean,
    isBusy: Boolean,
    onTextChanged: (String) -> Unit,
    onSend: () -> Unit,
    onPhotoPicked: (String) -> Unit,
    onOfferClick: () -> Unit,
) {
    // El selector de fotos del sistema no necesita pedir permisos.
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { onPhotoPicked(it.toString()) }
    }
    Surface(tonalElevation = 3.dp, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
            // Botones con icono y texto: no hay que adivinar qué hace cada icono.
            Row {
                TextButton(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    enabled = !isBusy,
                ) {
                    Icon(Icons.Outlined.Image, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.chat_photo))
                }
                // Solo el vendedor hace ofertas, y solo mientras no hay nada acordado.
                if (canMakeOffers) {
                    TextButton(onClick = onOfferClick, enabled = !isBusy) {
                        Icon(Icons.Outlined.LocalOffer, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.chat_offer_make))
                    }
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 4.dp),
            ) {
                OutlinedTextField(
                    value = text,
                    onValueChange = onTextChanged,
                    label = { Text(stringResource(R.string.chat_input_label)) },
                    maxLines = 4,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(onClick = onSend, enabled = text.isNotBlank()) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = stringResource(R.string.chat_send),
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ChatConversationPreview() {
    ProyectoPAMNTheme {
        ChatConversationContent(
            state = ChatConversationUiState(
                isLoading = false,
                conversation = Conversation(
                    chat = Chat(productTitle = "Bicicleta de montaña", sellerId = "ana", buyerId = "yo"),
                    currentUserId = "yo",
                    otherUser = UserProfile(username = "Ana"),
                    messages = listOf(
                        ChatMessage(id = "1", senderId = "yo", text = "Hola, ¿sigue disponible?", timestamp = 1),
                        ChatMessage(id = "2", senderId = "ana", text = "¡Sí! Te la dejo más barata.", timestamp = 2),
                        ChatMessage(id = "3", senderId = "ana", offer = PriceOffer(9500), timestamp = 3),
                    ),
                ),
            ),
            onBack = {},
            onRetry = {},
            onTextChanged = {},
            onSend = {},
            onSendPhoto = {},
            onSendOffer = {},
            onAnswerOffer = { _, _ -> },
            onConfirmSale = {},
            onCompleteSale = {},
        )
    }
}
