package com.kkamaraj.cashbacktracker.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kkamaraj.cashbacktracker.data.CardCatalog
import com.kkamaraj.cashbacktracker.data.CashbackOffer
import com.kkamaraj.cashbacktracker.data.SpendCategory
import com.kkamaraj.cashbacktracker.domain.CardRecommendation
import com.kkamaraj.cashbacktracker.domain.CashbackRanker
import com.kkamaraj.cashbacktracker.ui.components.CreditCardArt
import com.kkamaraj.cashbacktracker.ui.components.RatePill
import com.kkamaraj.cashbacktracker.ui.components.formatRate
import com.kkamaraj.cashbacktracker.ui.components.icon
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val shortDate = DateTimeFormatter.ofPattern("MMM d")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    catalog: CardCatalog,
    ownedCardIds: Set<String>,
    onEditCards: () -> Unit,
    today: LocalDate = remember { LocalDate.now() },
) {
    var category by rememberSaveable { mutableStateOf<SpendCategory?>(null) }
    val ownedCards = remember(catalog, ownedCardIds) { catalog.cards.filter { it.id in ownedCardIds } }
    val ranked = remember(ownedCards, category, today) {
        CashbackRanker.rank(ownedCards, catalog.offers, category, today)
    }
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text("Your wallet") },
                actions = {
                    IconButton(onClick = onEditCards) {
                        Icon(Icons.Outlined.EditNote, contentDescription = "Edit cards")
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = padding.calculateTopPadding(), bottom = padding.calculateBottomPadding() + 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                CategoryPicker(selected = category, onSelect = { category = it })
            }
            val best = ranked.firstOrNull()
            if (category != null && best != null) {
                item { BestPickBanner(best, category!!, Modifier.padding(horizontal = 16.dp)) }
            }
            items(ranked, key = { it.card.id }) { rec ->
                CardWithOffers(
                    rec = rec,
                    category = category,
                    isBest = category != null && rec === best,
                    modifier = Modifier.padding(horizontal = 16.dp).animateItem(),
                )
            }
            item {
                Text(
                    "Offers as of ${LocalDate.parse(catalog.asOf).format(DateTimeFormatter.ofPattern("MMM d, yyyy"))}. " +
                        "Rates are sample data based on issuers' published structures; confirm terms with your issuer.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }
    }
}

@Composable
private fun CategoryPicker(selected: SpendCategory?, onSelect: (SpendCategory?) -> Unit) {
    Column {
        Text(
            "Where are you shopping?",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        Spacer(Modifier.height(8.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                FilterChip(selected = selected == null, onClick = { onSelect(null) }, label = { Text("All offers") })
            }
            items(SpendCategory.shoppable) { c ->
                FilterChip(
                    selected = selected == c,
                    onClick = { onSelect(if (selected == c) null else c) },
                    label = { Text(c.label) },
                    leadingIcon = { Icon(c.icon(), contentDescription = null, Modifier.size(18.dp)) },
                )
            }
        }
    }
}

@Composable
private fun BestPickBanner(best: CardRecommendation, category: SpendCategory, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.EmojiEvents, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "Use ${best.card.issuer} ${best.card.name}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    "${formatRate(best.effectiveRatePercent)} back on ${category.label.lowercase()}" +
                        (best.winningOffer?.takeIf { it.requiresActivation }?.let { " · activate offer first" } ?: ""),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
    }
}

@Composable
private fun CardWithOffers(
    rec: CardRecommendation,
    category: SpendCategory?,
    isBest: Boolean,
    modifier: Modifier = Modifier,
) {
    ElevatedCard(modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            CreditCardArt(
                card = rec.card,
                badge = category?.let {
                    { RatePill("${formatRate(rec.effectiveRatePercent)} on ${it.label.lowercase()}", highlighted = isBest) }
                },
            )
            Spacer(Modifier.height(12.dp))
            val offers = rec.activeOffers
            if (offers.isEmpty()) {
                Text(
                    "No bonus offers right now. Earns ${formatRate(rec.card.baseRatePercent)} on everything.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                )
            } else {
                Text(
                    "Active offers",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
                offers.forEachIndexed { i, offer ->
                    if (i > 0) HorizontalDivider(Modifier.padding(start = 40.dp))
                    OfferRow(offer, emphasized = offer.id == rec.winningOffer?.id)
                }
            }
        }
    }
}

@Composable
private fun OfferRow(offer: CashbackOffer, emphasized: Boolean) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 10.dp), verticalAlignment = Alignment.Top) {
        Icon(
            offer.category.icon(),
            contentDescription = offer.category.label,
            tint = if (emphasized) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp),
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                offer.title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (emphasized) FontWeight.SemiBold else FontWeight.Normal,
            )
            offer.details?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            offer.capNote?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            val end = offer.end
            if (end != null || offer.requiresActivation) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    end?.let {
                        AssistChip(onClick = {}, label = { Text("Ends ${it.format(shortDate)}") }, enabled = false,
                            colors = AssistChipDefaults.assistChipColors(disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant))
                    }
                    if (offer.requiresActivation) {
                        AssistChip(onClick = {}, label = { Text("Activation required") }, enabled = false,
                            colors = AssistChipDefaults.assistChipColors(disabledLabelColor = MaterialTheme.colorScheme.tertiary))
                    }
                }
            }
        }
        Spacer(Modifier.width(8.dp))
        Text(
            formatRate(offer.ratePercent),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = if (emphasized) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        )
    }
}
