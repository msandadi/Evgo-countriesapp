package com.example.countriesapp.data

import com.example.countriesapp.domain.DetailedCountry
import com.example.countriesapp.domain.SimpleCountry
import com.plcoding.CountriesQuery
import com.plcoding.CountryQuery
import org.junit.Assert.assertEquals
import org.junit.Test

class CountryMapperTest {

    @Test
    fun `toSimpleCountry maps all fields when present`() {
        val country = CountriesQuery.Country(
            name = "Germany",
            code = "DE",
            capital = "Berlin",
            emoji = "🇩🇪",
            currency = "EUR"
        )

        val result = country.toSimpleCountry()

        assertEquals(
            SimpleCountry(
                code = "DE",
                name = "Germany",
                emoji = "🇩🇪",
                capital = "Berlin",
                currency = "EUR"
            ),
            result
        )
    }

    @Test
    fun `toSimpleCountry defaults null capital and currency to empty string`() {
        val country = CountriesQuery.Country(
            name = "Germany",
            code = "DE",
            capital = null,
            emoji = "🇩🇪",
            currency = null
        )

        val result = country.toSimpleCountry()

        assertEquals("", result.capital)
        assertEquals("", result.currency)
    }

    @Test
    fun `toDetailedCountry maps all fields including nested languages and continent`() {
        val country = CountryQuery.Country(
            name = "Germany",
            code = "DE",
            capital = "Berlin",
            emoji = "🇩🇪",
            currency = "EUR",
            languages = listOf(CountryQuery.Language(name = "German")),
            continent = CountryQuery.Continent(name = "Europe")
        )

        val result = country.toDetailedCountry()

        assertEquals(
            DetailedCountry(
                code = "DE",
                name = "Germany",
                emoji = "🇩🇪",
                capital = "Berlin",
                currency = "EUR",
                languages = listOf("German"),
                continent = "Europe"
            ),
            result
        )
    }

    @Test
    fun `toDetailedCountry defaults null capital and currency to empty string`() {
        val country = CountryQuery.Country(
            name = "Germany",
            code = "DE",
            capital = null,
            emoji = "🇩🇪",
            currency = null,
            languages = emptyList(),
            continent = CountryQuery.Continent(name = "Europe")
        )

        val result = country.toDetailedCountry()

        assertEquals("", result.capital)
        assertEquals("", result.currency)
    }
}
