package com.kkamaraj.cashbacktracker.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/**
 * Source of the card catalog and issuer-published cashback offers.
 *
 * Issuers don't expose a public offers API, so the app ships a bundled catalog.
 * Swap in a network-backed implementation (e.g. your own backend that scrapes or
 * licenses issuer data) without touching the UI.
 */
interface CardCatalogRepository {
    suspend fun catalog(): CardCatalog
}

object CatalogParser {
    private val json = Json { ignoreUnknownKeys = true }

    fun parse(text: String): CardCatalog = json.decodeFromString(CardCatalog.serializer(), text)
}

class AssetCardCatalogRepository(
    private val context: Context,
    private val assetName: String = "catalog.json",
) : CardCatalogRepository {

    private val mutex = Mutex()
    private var cached: CardCatalog? = null

    override suspend fun catalog(): CardCatalog = mutex.withLock {
        cached ?: withContext(Dispatchers.IO) {
            context.assets.open(assetName).bufferedReader().use { CatalogParser.parse(it.readText()) }
        }.also { cached = it }
    }
}
