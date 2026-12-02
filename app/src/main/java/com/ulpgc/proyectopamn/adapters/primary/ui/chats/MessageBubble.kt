package com.ulpgc.proyectopamn.adapters.primary.ui.chats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ulpgc.proyectopamn.R
import com.ulpgc.proyectopamn.adapters.primary.ui.components.ProductImage
import com.ulpgc.proyectopamn.adapters.primary.ui.components.formatPrice
import com.ulpgc.proyectopamn.domain.model.ChatMessage
import com.ulpgc.proyectopamn.domain.model.OfferStatus
import com.ulpgc.proyectopamn.domain.model.PriceOffer

/**
 * Un mensaje: texto, foto u oferta.
 *
 * @param senderName "Tú" o el nombre de la otra persona. No se ve, pero TalkBack lo lee:
 *   sin ver el lado ni el color, hace falta saber quién habla.
 * @param isOpenOffer es la oferta que todavía se puede contestar.
 * @param canAnswer quien mira es el comprador, así que ve los botones.
 */
@Composable
fun MessageBubble(
    message: ChatMessage,
    isMine: Boolean,
    senderName: String,
    isOpenOffer: Boolean,
    canAnswer: Boolean,
    isBusy: Boolean,
    onAnswerOffer: (accept: Boolean) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val time = if (message.isPending) stringResource(R.string.chat_sending)
    else formatMessageTime(message.timestamp)
    val offer = message.offer
    val body = when {
        offer != null -> stringResource(R.string.chat_offer_title, formatPrice(offer.priceInCents)) +
            ". " + stringResource(offerStatusRes(offer, isOpenOffer))
        message.imageUrl != null -> stringResource(R.string.chat_photo)
        else -> message.text
    }
    val description = stringResource(R.string.chat_message_description, senderName, body, time)

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = if (isMine) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isMine) colors.primaryContainer else colors.surfaceVariant,
                contentColor = if (isMine) colors.onPrimaryContainer else colors.onSurfaceVariant,
            ),
            modifier = Modifier.widthIn(max = 300.dp),
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Column(
                    modifier = Modifier.semantics(mergeDescendants = true) { contentDescription = description },
                ) {
                    when {
                        offer != null -> OfferText(offer, isOpenOffer)
                        message.imageUrl != null -> ProductImage(
                            imageUrl = message.imageUrl,
                            modifier = Modifier
                                .size(220.dp)
                                .clip(RoundedCornerShape(8.dp)),
                        )
                        else -> Text(text = message.text, style = MaterialTheme.typography.bodyLarge)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = time,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.align(Alignment.End),
                    )
                }
                if (isOpenOffer && canAnswer) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onAnswerOffer(false) }, enabled = !isBusy) {
                            Text(stringResource(R.string.chat_offer_reject))
                        }
                        Button(onClick = { onAnswerOffer(true) }, enabled = !isBusy) {
                            Text(stringResource(R.string.chat_offer_accept))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OfferText(offer: PriceOffer, isOpen: Boolean) {
    Text(
        text = stringResource(R.string.chat_offer_title, formatPrice(offer.priceInCents)),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
    )
    // El estado va en texto, no solo en color.
    Text(text = stringResource(offerStatusRes(offer, isOpen)), style = MaterialTheme.typography.bodyMedium)
}

private fun offerStatusRes(offer: PriceOffer, isOpen: Boolean): Int = when {
    offer.status == OfferStatus.ACCEPTED -> R.string.chat_offer_accepted
    offer.status == OfferStatus.REJECTED -> R.string.chat_offer_rejected
    isOpen -> R.string.chat_offer_pending
    else -> R.string.chat_offer_replaced
}
