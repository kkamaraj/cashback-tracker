package com.kkamaraj.cashbacktracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AllInclusive
import androidx.compose.material.icons.outlined.Flight
import androidx.compose.material.icons.outlined.LocalGasStation
import androidx.compose.material.icons.outlined.LocalPharmacy
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import com.kkamaraj.cashbacktracker.data.CreditCard
import com.kkamaraj.cashbacktracker.data.SpendCategory

fun SpendCategory.icon(): ImageVector = when (this) {
    SpendCategory.GROCERY -> Icons.Outlined.ShoppingCart
    SpendCategory.DINING -> Icons.Outlined.Restaurant
    SpendCategory.GAS -> Icons.Outlined.LocalGasStation
    SpendCategory.TRAVEL -> Icons.Outlined.Flight
    SpendCategory.ONLINE -> Icons.Outlined.ShoppingBag
    SpendCategory.DRUGSTORE -> Icons.Outlined.LocalPharmacy
    SpendCategory.ENTERTAINMENT -> Icons.Outlined.Movie
    SpendCategory.EVERYTHING -> Icons.Outlined.AllInclusive
}

/** 5.0 -> "5%", 1.5 -> "1.5%". */
fun formatRate(percent: Double): String =
    if (percent % 1.0 == 0.0) "${percent.toInt()}%" else "$percent%"

private fun CreditCard.brush(): Brush = Brush.linearGradient(
    listOf(Color(colorStart.toColorInt()), Color(colorEnd.toColorInt())),
)

/** Full-width card art with issuer, product name and network. */
@Composable
fun CreditCardArt(card: CreditCard, modifier: Modifier = Modifier, badge: (@Composable () -> Unit)? = null) {
    Box(
        modifier
            .fillMaxWidth()
            .aspectRatio(1.9f)
            .clip(RoundedCornerShape(16.dp))
            .background(card.brush())
            .padding(18.dp),
    ) {
        Column(Modifier.align(Alignment.TopStart)) {
            Text(card.issuer.uppercase(), color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelMedium)
            Text(
                card.name,
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            card.network,
            color = Color.White,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.BottomEnd),
        )
        Text(
            "•••• Base ${formatRate(card.baseRatePercent)}",
            color = Color.White.copy(alpha = 0.85f),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.align(Alignment.BottomStart),
        )
        if (badge != null) Box(Modifier.align(Alignment.TopEnd)) { badge() }
    }
}

/** Small gradient swatch used in lists. */
@Composable
fun CardSwatch(card: CreditCard, width: Dp = 56.dp) {
    Box(
        Modifier
            .size(width = width, height = width / 1.6f)
            .clip(RoundedCornerShape(6.dp))
            .background(card.brush()),
    )
}

@Composable
fun RatePill(text: String, highlighted: Boolean, modifier: Modifier = Modifier) {
    val bg = if (highlighted) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.92f)
    val fg = if (highlighted) MaterialTheme.colorScheme.onPrimary else Color(0xFF1C1B1F)
    Row(
        modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.Center,
    ) {
        Text(text, color = fg, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
    }
}
