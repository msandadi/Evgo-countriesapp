package com.example.countriesapp.data

import com.example.countriesapp.domain.DetailedCountry
import com.example.countriesapp.domain.SimpleCountry
import com.plcoding.CountriesQuery
import com.plcoding.CountryQuery

fun CountriesQuery.Country.toSimpleCountry(): SimpleCountry {
    return SimpleCountry(
        code = code,
        name = name,
        emoji = emoji,
        capital = capital ?: "",
        currency = currency ?: ""
    )
}

fun CountryQuery.Country.toDetailedCountry(): DetailedCountry {
    return DetailedCountry(
        code = code,
        name = name,
        emoji = emoji,
        capital = capital ?: "",
        currency = currency ?: "",
        languages = languages.mapNotNull { it.name },
        continent = continent.name
    )
}

