package com.kkamaraj.cashbacktracker

import com.kkamaraj.cashbacktracker.data.CatalogParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.LocalDate

/** Guards the bundled catalog against typos when it's edited by hand. */
class CatalogTest {

    private val catalog = CatalogParser.parse(File("src/main/assets/catalog.json").readText())

    @Test
    fun `ids are unique`() {
        assertEquals(catalog.cards.size, catalog.cards.map { it.id }.toSet().size)
        assertEquals(catalog.offers.size, catalog.offers.map { it.id }.toSet().size)
    }

    @Test
    fun `every offer points at a known card with a valid date range`() {
        val cardIds = catalog.cards.map { it.id }.toSet()
        catalog.offers.forEach { offer ->
            assertTrue("${offer.id} -> unknown card ${offer.cardId}", offer.cardId in cardIds)
            offer.end?.let { assertTrue("${offer.id} ends before it starts", !it.isBefore(offer.start)) }
        }
        LocalDate.parse(catalog.asOf)
    }

    @Test
    fun `card colors parse`() {
        val hex = Regex("^#[0-9A-Fa-f]{6}$")
        catalog.cards.forEach {
            assertTrue(it.id, hex.matches(it.colorStart) && hex.matches(it.colorEnd))
        }
    }
}
