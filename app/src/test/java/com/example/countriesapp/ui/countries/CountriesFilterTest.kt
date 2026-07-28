package com.example.countriesapp.ui.countries

import com.example.countriesapp.domain.SimpleCountry
import org.junit.Assert.assertEquals
import org.junit.Test

class CountriesFilterTest {

    private val unitedStates = SimpleCountry(
        code = "US",
        name = "United States",
        emoji = "🇺🇸",
        capital = "Washington",
        currency = "USD"
    )
    private val germany = SimpleCountry(
        code = "DE",
        name = "Germany",
        emoji = "🇩🇪",
        capital = "Berlin",
        currency = "EUR"
    )
    private val france = SimpleCountry(
        code = "FR",
        name = "France",
        emoji = "🇫🇷",
        capital = "Paris",
        currency = "EUR"
    )
    private val allCountries = listOf(unitedStates, germany, france)

    @Test
    fun `matches by name case-insensitively`() {
        assertEquals(listOf(germany), allCountries.filterByQuery("germ"))
    }

    @Test
    fun `matches by capital`() {
        assertEquals(listOf(france), allCountries.filterByQuery("paris"))
    }

    @Test
    fun `matches multiple countries by currency`() {
        assertEquals(listOf(germany, france), allCountries.filterByQuery("eur"))
    }

    @Test
    fun `blank query returns the full list unchanged`() {
        assertEquals(allCountries, allCountries.filterByQuery("   "))
    }

    @Test
    fun `no match returns an empty list`() {
        assertEquals(emptyList<SimpleCountry>(), allCountries.filterByQuery("zzz"))
    }
}
