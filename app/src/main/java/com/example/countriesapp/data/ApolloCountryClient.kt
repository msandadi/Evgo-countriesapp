package com.example.countriesapp.data

import com.apollographql.apollo.ApolloClient
import com.example.countriesapp.domain.CountryClient
import com.example.countriesapp.domain.DetailedCountry
import com.example.countriesapp.domain.SimpleCountry
import com.plcoding.CountriesQuery
import com.plcoding.CountryQuery

class ApolloCountryClient(
    private val apolloClient: ApolloClient
): CountryClient {

    override suspend fun getCountries(): List<SimpleCountry> {
       return apolloClient
           .query(CountriesQuery())
           .execute()
           .data
           ?.countries
           ?.map { it.toSimpleCountry() }
           ?: emptyList()
    }

    override suspend fun getCountry(code: String): DetailedCountry? {
        return apolloClient
            .query(CountryQuery(code))
            .execute()
            .data
            ?.country
            ?.toDetailedCountry()
    }
}