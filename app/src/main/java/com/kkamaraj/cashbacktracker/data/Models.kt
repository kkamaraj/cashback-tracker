package com.kkamaraj.cashbacktracker.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.LocalDate

/** Where a purchase happens. Offers are published against one of these. */
@Serializable
enum class SpendCategory(val label: String) {
    @SerialName("grocery") GROCERY("Grocery"),
    @SerialName("dining") DINING("Dining"),
    @SerialName("gas") GAS("Gas"),
    @SerialName("travel") TRAVEL("Travel"),
    @SerialName("online") ONLINE("Online shopping"),
    @SerialName("drugstore") DRUGSTORE("Drugstore"),
    @SerialName("entertainment") ENTERTAINMENT("Streaming & entertainment"),
    @SerialName("everything") EVERYTHING("Everything else");

    companion object {
        /** Categories a shopper can pick from (EVERYTHING is the fallback, not a destination). */
        val shoppable: List<SpendCategory> = entries.filter { it != EVERYTHING }
    }
}

@Serializable
data class CreditCard(
    val id: String,
    val issuer: String,
    val name: String,
    val network: String,
    /** Cashback percent earned on any purchase not covered by an offer. */
    val baseRatePercent: Double,
    /** Card art gradient, as #RRGGBB. */
    val colorStart: String,
    val colorEnd: String,
)

@Serializable
data class CashbackOffer(
    val id: String,
    val cardId: String,
    val category: SpendCategory,
    val ratePercent: Double,
    val title: String,
    val details: String? = null,
    /** ISO-8601 date, inclusive. */
    val startDate: String,
    /** ISO-8601 date, inclusive. Null means the offer is ongoing. */
    val endDate: String? = null,
    val capNote: String? = null,
    val requiresActivation: Boolean = false,
) {
    val start: LocalDate get() = LocalDate.parse(startDate)
    val end: LocalDate? get() = endDate?.let(LocalDate::parse)

    fun isActiveOn(day: LocalDate): Boolean =
        !day.isBefore(start) && (end?.let { !day.isAfter(it) } ?: true)
}

@Serializable
data class CardCatalog(
    /** Date the catalog was last refreshed from issuer publications. */
    val asOf: String,
    val cards: List<CreditCard>,
    val offers: List<CashbackOffer>,
)
