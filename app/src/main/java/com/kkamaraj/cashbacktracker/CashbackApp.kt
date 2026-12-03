package com.kkamaraj.cashbacktracker

import android.app.Application
import com.kkamaraj.cashbacktracker.data.AssetCardCatalogRepository
import com.kkamaraj.cashbacktracker.data.CardCatalogRepository
import com.kkamaraj.cashbacktracker.data.UserCardsRepository

/** Manual dependency container; small enough that a DI framework isn't worth it yet. */
class CashbackApp : Application() {
    val catalogRepository: CardCatalogRepository by lazy { AssetCardCatalogRepository(this) }
    val userCardsRepository: UserCardsRepository by lazy { UserCardsRepository(this) }
}
