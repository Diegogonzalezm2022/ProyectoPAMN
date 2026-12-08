package com.ulpgc.proyectopamn.adapters.primary.ui.chats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ulpgc.proyectopamn.R
import com.ulpgc.proyectopamn.adapters.primary.ui.components.AppCardStyle
import com.ulpgc.proyectopamn.adapters.primary.ui.components.softShadow
import com.ulpgc.proyectopamn.adapters.primary.ui.components.EmptyScreen
import com.ulpgc.proyectopamn.adapters.primary.ui.components.ErrorScreen
import com.ulpgc.proyectopamn.adapters.primary.ui.components.LoadingScreen
import com.ulpgc.proyectopamn.adapters.primary.ui.components.UserAvatar
import com.ulpgc.proyectopamn.config.AppDependencyContainer
import com.ulpgc.proyectopamn.domain.model.Chat
import com.ulpgc.proyectopamn.domain.model.ChatStatus
import com.ulpgc.proyectopamn.domain.model.ChatPreview
import com.ulpgc.proyectopamn.domain.model.MessageType
import com.ulpgc.proyectopamn.domain.model.UserProfile
import com.ulpgc.proyectopamn.ui.theme.ProyectoPAMNTheme

/**
 * Lista de chats con dos secciones (Comprando / Vendiendo).
 *
 * @param userId quien tiene la sesión: cada usuario estrena ViewModel, para no ver chats de otro.
 */
@Composable
fun ChatsScreen(
    userId: String,
    onChatClick: (Chat) -> Unit = {},
) {
    val context = LocalContext.current
    val viewModel: ChatsViewModel = viewModel(
        key = "chats_$userId",
        factory = AppDependencyContainer.getChatsViewModelFactory(context),
    )
    // Cambiar `attempt` vuelve a lanzar el efecto: así funciona "Reintentar".
    var attempt by remember { mutableIntStateOf(0) }
    LaunchedEffect(userId, attempt) {
        viewModel.observeChats()
    }

    ChatsContent(
        state = viewModel.uiState,
        onTabSelected = viewModel::onTabSelected,
        onRetry = { attempt++ },
        onChatClick = onChatClick,
    )
}

@Composable
fun ChatsContent(
    state: ChatsUiState,
    onTabSelected: (Int) -> Unit,
    onRetry: () -> Unit,
    onChatClick: (Chat) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = stringResource(R.string.chats_title),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier
                .padding(16.dp)
                .semantics { heading() },
        )

        PrimaryTabRow(selectedTabIndex = state.selectedTab) {
            Tab(
                selected = state.selectedTab == 0,
                onClick = { onTabSelected(0) },
                text = { Text(stringResource(R.string.chats_tab_buying, state.buyerChats.size)) },
                // La pestaña no elegida en gris: si las dos son azules no se ve cuál está activa.
                unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Tab(
                selected = state.selectedTab == 1,
                onClick = { onTabSelected(1) },
                text = { Text(stringResource(R.string.chats_tab_selling, state.sellerChats.size)) },
                unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        val isBuying = state.selectedTab == 0
        val chats = if (isBuying) state.buyerChats else state.sellerChats
        when {
            state.isLoading -> LoadingScreen(R.string.chats_loading)
            state.errorRes != null -> ErrorScreen(state.errorRes, onRetry)
            chats.isEmpty() -> EmptyScreen(
                icon = Icons.Outlined.ChatBubbleOutline,
                titleRes = if (isBuying) R.string.chats_empty_buying_title else R.string.chats_empty_selling_title,
                messageRes = if (isBuying) R.string.chats_empty_buying_message else R.string.chats_empty_selling_message,
            )
            else -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(chats, key = { it.chat.id }) { preview ->
                    ChatItemCard(preview, onClick = { onChatClick(preview.chat) })
                }
            }
        }
    }
}

@Composable
private fun ChatItemCard(preview: ChatPreview, onClick: () -> Unit) {
    val chat = preview.chat
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .softShadow(MaterialTheme.shapes.medium),
        colors = AppCardStyle.colors(),
        border = AppCardStyle.border(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            UserAvatar(photoUrl = preview.otherUser?.photoUrl)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = otherUserName(preview.otherUser),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = chat.productTitle,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = when (chat.lastMessageType) {
                        MessageType.TEXT -> chat.lastMessage
                        MessageType.PHOTO -> stringResource(R.string.chats_last_photo)
                        MessageType.OFFER -> stringResource(R.string.chats_last_offer)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                // Se ve de un vistazo qué chats tienen una venta en marcha o están cerrados.
                chatStatusLabel(chat)?.let {
                    Text(
                        text = stringResource(it),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = formatChatTime(chat.lastMessageTimestamp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun chatStatusLabel(chat: Chat): Int? = when {
    chat.isAwaitingSaleDecision -> R.string.chats_status_offer_accepted
    chat.status == ChatStatus.SALE_IN_PROGRESS -> R.string.chats_status_sale_in_progress
    chat.status == ChatStatus.PRODUCT_SOLD -> R.string.chats_status_product_sold
    chat.status == ChatStatus.SALE_COMPLETED -> R.string.chats_status_sale_completed
    else -> null
}

/** Nombre de la otra persona, o "Usuario" si no se ha podido cargar o borró su cuenta. */
@Composable
internal fun otherUserName(user: UserProfile?): String =
    user?.username?.ifBlank { null } ?: stringResource(R.string.chat_unknown_user)

@Preview(showBackground = true)
@Composable
private fun ChatsPreview() {
    ProyectoPAMNTheme {
        ChatsContent(
            state = ChatsUiState(
                isLoading = false,
                buyerChats = listOf(
                    ChatPreview(
                        chat = Chat(
                            id = "1",
                            productTitle = "Bicicleta de montaña",
                            lastMessage = "¿Sigue disponible?",
                            lastMessageTimestamp = 1_764_331_200_000,
                        ),
                        otherUser = UserProfile(username = "Ana"),
                    ),
                ),
            ),
            onTabSelected = {},
            onRetry = {},
            onChatClick = {},
        )
    }
}
