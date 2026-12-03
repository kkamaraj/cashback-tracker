package com.kkamaraj.cashbacktracker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.kkamaraj.cashbacktracker.CashbackApp
import com.kkamaraj.cashbacktracker.data.CardCatalog
import com.kkamaraj.cashbacktracker.data.CardCatalogRepository
import com.kkamaraj.cashbacktracker.data.UserCardsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(
    catalogRepository: CardCatalogRepository,
    private val userCards: UserCardsRepository,
) : ViewModel() {

    sealed interface State {
        data object Loading : State
        /** [ownedCardIds] is empty until the user finishes onboarding. */
        data class Ready(val catalog: CardCatalog, val ownedCardIds: Set<String>) : State
    }

    val state: StateFlow<State> =
        combine(flow { emit(catalogRepository.catalog()) }, userCards.ownedCardIds) { catalog, owned ->
            val known = catalog.cards.mapTo(HashSet()) { it.id }
            // Drop ids for cards that were removed from the catalog.
            State.Ready(catalog, owned.orEmpty().filterTo(LinkedHashSet()) { it in known })
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), State.Loading)

    fun saveOwnedCards(ids: Set<String>) {
        viewModelScope.launch { userCards.setOwnedCards(ids) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as CashbackApp
                MainViewModel(app.catalogRepository, app.userCardsRepository)
            }
        }
    }
}
