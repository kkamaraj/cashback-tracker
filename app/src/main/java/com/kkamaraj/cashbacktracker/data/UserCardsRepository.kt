package com.kkamaraj.cashbacktracker.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.userCardsStore: DataStore<Preferences> by preferencesDataStore(name = "user_cards")

/** Remembers which cards the user holds. Null means onboarding hasn't been completed. */
class UserCardsRepository(context: Context) {

    private val store = context.applicationContext.userCardsStore

    val ownedCardIds: Flow<Set<String>?> = store.data.map { it[OWNED_CARD_IDS] }

    suspend fun setOwnedCards(ids: Set<String>) {
        store.edit { it[OWNED_CARD_IDS] = ids }
    }

    private companion object {
        val OWNED_CARD_IDS = stringSetPreferencesKey("owned_card_ids")
    }
}
