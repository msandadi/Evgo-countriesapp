package com.example.countriesapp.ui.countries

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.countriesapp.domain.CountryClient
import com.example.countriesapp.domain.SimpleCountry
import com.example.countriesapp.ui.UiState
import com.example.countriesapp.ui.resultOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CountriesViewModel(
    private val countryClient: CountryClient
) : ViewModel() {

    private val _countriesState = MutableStateFlow<UiState<List<SimpleCountry>>>(UiState.Loading)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val uiState: StateFlow<UiState<List<SimpleCountry>>> =
        combine(_countriesState, _searchQuery) { state, query ->
            if (state is UiState.Success) {
                UiState.Success(state.data.filterByQuery(query))
            } else {
                state
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UiState.Loading
        )

    init {
        loadCountries()
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun loadCountries() {
        viewModelScope.launch {
            _countriesState.value = UiState.Loading
            _countriesState.value = resultOf { countryClient.getCountries() }
        }
    }

    class Factory(private val countryClient: CountryClient) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            @Suppress("UNCHECKED_CAST")
            return CountriesViewModel(countryClient) as T
        }
    }
}

fun List<SimpleCountry>.filterByQuery(query: String): List<SimpleCountry> {
    if (query.isBlank()) return this
    return filter { country ->
        country.name.contains(query, ignoreCase = true) ||
            country.capital.contains(query, ignoreCase = true) ||
            country.currency.contains(query, ignoreCase = true)
    }
}
