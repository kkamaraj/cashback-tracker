package com.kkamaraj.cashbacktracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kkamaraj.cashbacktracker.ui.MainViewModel
import com.kkamaraj.cashbacktracker.ui.home.HomeScreen
import com.kkamaraj.cashbacktracker.ui.onboarding.OnboardingScreen
import com.kkamaraj.cashbacktracker.ui.theme.CashbackTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CashbackTheme { CashbackRoot() }
        }
    }
}

@Composable
private fun CashbackRoot(viewModel: MainViewModel = viewModel(factory = MainViewModel.Factory)) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var editingCards by rememberSaveable { mutableStateOf(false) }

    when (val s = state) {
        MainViewModel.State.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) {
            CircularProgressIndicator()
        }

        is MainViewModel.State.Ready -> if (s.ownedCardIds.isEmpty() || editingCards) {
            BackHandler(enabled = editingCards && s.ownedCardIds.isNotEmpty()) { editingCards = false }
            OnboardingScreen(
                catalog = s.catalog,
                initiallySelected = s.ownedCardIds,
                isEditing = s.ownedCardIds.isNotEmpty(),
                onDone = { ids ->
                    viewModel.saveOwnedCards(ids)
                    editingCards = false
                },
                onCancel = { editingCards = false },
            )
        } else {
            HomeScreen(
                catalog = s.catalog,
                ownedCardIds = s.ownedCardIds,
                onEditCards = { editingCards = true },
            )
        }
    }
}
