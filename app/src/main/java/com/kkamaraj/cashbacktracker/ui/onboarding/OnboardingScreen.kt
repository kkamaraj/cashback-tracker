package com.kkamaraj.cashbacktracker.ui.onboarding

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.kkamaraj.cashbacktracker.data.CardCatalog
import com.kkamaraj.cashbacktracker.data.CreditCard
import com.kkamaraj.cashbacktracker.ui.components.CardSwatch
import com.kkamaraj.cashbacktracker.ui.components.formatRate

/** Lets the user pick the cards in their wallet. Also reused for editing that list later. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    catalog: CardCatalog,
    initiallySelected: Set<String>,
    isEditing: Boolean,
    onDone: (Set<String>) -> Unit,
    onCancel: () -> Unit,
) {
    var selected by rememberSaveable { mutableStateOf(initiallySelected.toList()) }
    var query by rememberSaveable { mutableStateOf("") }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    val grouped = remember(catalog, query) {
        catalog.cards
            .filter { query.isBlank() || "${it.issuer} ${it.name}".contains(query.trim(), ignoreCase = true) }
            .groupBy { it.issuer }
            .toSortedMap()
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = { Text(if (isEditing) "Edit your cards" else "Which cards do you have?") },
                navigationIcon = {
                    if (isEditing) {
                        IconButton(onClick = onCancel) {
                            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                Button(
                    onClick = { onDone(selected.toSet()) },
                    enabled = selected.isNotEmpty(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(16.dp),
                ) {
                    val n = selected.size
                    Text(
                        when {
                            n == 0 -> "Select at least one card"
                            isEditing -> "Save ($n)"
                            else -> "Continue with $n card${if (n == 1) "" else "s"}"
                        },
                    )
                }
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = padding.calculateTopPadding(), bottom = padding.calculateBottomPadding() + 8.dp),
        ) {
            item {
                Column(Modifier.padding(horizontal = 16.dp)) {
                    if (!isEditing) {
                        Text(
                            "Pick every credit card in your wallet. We'll show which one earns the most cashback wherever you shop.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.padding(top = 12.dp))
                    }
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                        placeholder = { Text("Search cards or banks") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            if (grouped.isEmpty()) {
                item {
                    Text(
                        "No cards match \"$query\".",
                        modifier = Modifier.padding(24.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            grouped.forEach { (issuer, cards) ->
                item(key = "header_$issuer") {
                    Text(
                        issuer,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 4.dp),
                    )
                }
                items(cards, key = { it.id }) { card ->
                    val checked = card.id in selected
                    CardRow(card, checked) {
                        selected = if (checked) selected - card.id else selected + card.id
                    }
                    HorizontalDivider(Modifier.padding(start = 88.dp))
                }
            }
        }
    }
}

@Composable
private fun CardRow(card: CreditCard, checked: Boolean, onToggle: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(role = Role.Checkbox, onClick = onToggle)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        CardSwatch(card)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(card.name, style = MaterialTheme.typography.bodyLarge)
            Text(
                "${card.network} · ${formatRate(card.baseRatePercent)} on everything",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Checkbox(checked = checked, onCheckedChange = null)
    }
}
