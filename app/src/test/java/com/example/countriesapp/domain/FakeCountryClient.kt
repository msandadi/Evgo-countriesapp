package com.example.countriesapp.domain

class FakeCountryClient(
    private val countries: List<SimpleCountry> = emptyList(),
    private val countriesError: Throwable? = null,
    private val country: DetailedCountry? = null,
    private val countryError: Throwable? = null
) : CountryClient {

    override suspend fun getCountries(): List<SimpleCountry> {
        countriesError?.let { throw it }
        return countries
    }

    override suspend fun getCountry(code: String): DetailedCountry? {
        countryError?.let { throw it }
        return country
    }
}
