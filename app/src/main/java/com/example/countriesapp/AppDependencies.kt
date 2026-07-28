package com.example.countriesapp

import com.apollographql.apollo.ApolloClient
import com.example.countriesapp.data.ApolloCountryClient
import com.example.countriesapp.domain.CountryClient

object AppDependencies {

    private const val COUNTRIES_ENDPOINT = "https://countries.trevorblades.com/graphql"

    val countryClient: CountryClient by lazy {
        ApolloCountryClient(
            ApolloClient.Builder()
                .serverUrl(COUNTRIES_ENDPOINT)
                .build()
        )
    }
}
