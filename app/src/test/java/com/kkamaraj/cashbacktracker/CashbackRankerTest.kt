package com.kkamaraj.cashbacktracker

import com.kkamaraj.cashbacktracker.data.CashbackOffer
import com.kkamaraj.cashbacktracker.data.CreditCard
import com.kkamaraj.cashbacktracker.data.SpendCategory
import com.kkamaraj.cashbacktracker.domain.CashbackRanker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class CashbackRankerTest {

    private val today = LocalDate.of(2026, 11, 27)

    private fun card(id: String, base: Double) = CreditCard(id, "Bank", id, "Visa", base, "#000000", "#FFFFFF")

    private fun offer(
        id: String, cardId: String, category: SpendCategory, rate: Double,
        start: String = "2026-01-01", end: String? = null,
    ) = CashbackOffer(id, cardId, category, rate, id, startDate = start, endDate = end)

    private val flat2 = card("flat2", 2.0)
    private val grocery6 = card("grocery6", 1.0)
    private val rotating = card("rotating", 1.0)

    private val offers = listOf(
        offer("g6", "grocery6", SpendCategory.GROCERY, 6.0),
        offer("r_q4", "rotating", SpendCategory.ONLINE, 5.0, "2026-10-01", "2026-12-31"),
        offer("r_q3", "rotating", SpendCategory.GROCERY, 5.0, "2026-07-01", "2026-09-30"),
    )

    @Test
    fun `best grocery card is the 6 percent card`() {
        val ranked = CashbackRanker.rank(listOf(flat2, grocery6, rotating), offers, SpendCategory.GROCERY, today)
        assertEquals(listOf("grocery6", "flat2", "rotating"), ranked.map { it.card.id })
        assertEquals(6.0, ranked[0].effectiveRatePercent, 0.0)
    }

    @Test
    fun `expired offers are ignored and base rate is the floor`() {
        val ranked = CashbackRanker.rank(listOf(rotating), offers, SpendCategory.GROCERY, today)
        assertEquals(1.0, ranked.single().effectiveRatePercent, 0.0)
        assertNull(ranked.single().winningOffer)
        assertEquals(listOf("r_q4"), ranked.single().activeOffers.map { it.id })
    }

    @Test
    fun `flat card wins categories without bonuses`() {
        val ranked = CashbackRanker.rank(listOf(grocery6, rotating, flat2), offers, SpendCategory.GAS, today)
        assertEquals("flat2", ranked.first().card.id)
    }

    @Test
    fun `offer end date is inclusive`() {
        val lastDay = LocalDate.of(2026, 12, 31)
        val ranked = CashbackRanker.rank(listOf(rotating), offers, SpendCategory.ONLINE, lastDay)
        assertEquals(5.0, ranked.single().effectiveRatePercent, 0.0)
        val after = CashbackRanker.rank(listOf(rotating), offers, SpendCategory.ONLINE, lastDay.plusDays(1))
        assertEquals(1.0, after.single().effectiveRatePercent, 0.0)
    }

    @Test
    fun `everything offers apply to any category`() {
        val promo = offer("promo", "flat2", SpendCategory.EVERYTHING, 3.0)
        val ranked = CashbackRanker.rank(listOf(grocery6, flat2), offers + promo, SpendCategory.DINING, today)
        assertEquals("flat2", ranked.first().card.id)
        assertEquals(3.0, ranked.first().effectiveRatePercent, 0.0)
    }

    @Test
    fun `no category ranks by best active offer`() {
        val ranked = CashbackRanker.rank(listOf(flat2, rotating, grocery6), offers, null, today)
        assertEquals(listOf("grocery6", "rotating", "flat2"), ranked.map { it.card.id })
    }
}
