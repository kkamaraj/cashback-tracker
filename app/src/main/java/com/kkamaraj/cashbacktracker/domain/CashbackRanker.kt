package com.kkamaraj.cashbacktracker.domain

import com.kkamaraj.cashbacktracker.data.CashbackOffer
import com.kkamaraj.cashbacktracker.data.CreditCard
import com.kkamaraj.cashbacktracker.data.SpendCategory
import java.time.LocalDate

data class CardRecommendation(
    val card: CreditCard,
    /** Offers live today, highest rate first. */
    val activeOffers: List<CashbackOffer>,
    /** Rate for the selected category (or the card's best rate when no category is selected). */
    val effectiveRatePercent: Double,
    /** The offer that produced [effectiveRatePercent]; null when the base rate wins. */
    val winningOffer: CashbackOffer?,
)

object CashbackRanker {

    /**
     * Ranks [cards] best-first for a purchase in [category] on [today].
     *
     * An offer counts for a category if it targets that category or is an EVERYTHING offer.
     * The card's base rate is the floor. With no category, cards are ranked by their single
     * best active offer. Ties keep the order of [cards].
     */
    fun rank(
        cards: List<CreditCard>,
        offers: List<CashbackOffer>,
        category: SpendCategory?,
        today: LocalDate,
    ): List<CardRecommendation> {
        val activeByCard = offers
            .filter { it.isActiveOn(today) }
            .groupBy { it.cardId }

        return cards.map { card ->
            val active = activeByCard[card.id].orEmpty().sortedByDescending { it.ratePercent }
            val candidates = if (category == null) {
                active
            } else {
                active.filter { it.category == category || it.category == SpendCategory.EVERYTHING }
            }
            val best = candidates.maxByOrNull { it.ratePercent }
                ?.takeIf { it.ratePercent > card.baseRatePercent }
            CardRecommendation(
                card = card,
                activeOffers = active,
                effectiveRatePercent = best?.ratePercent ?: card.baseRatePercent,
                winningOffer = best,
            )
        }.sortedByDescending { it.effectiveRatePercent }
    }
}
