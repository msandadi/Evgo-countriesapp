package com.example.countriesapp.ui.countries

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.countriesapp.domain.CountryClient
import com.example.countriesapp.domain.DetailedCountry
import com.example.countriesapp.ui.UiState
import com.example.countriesapp.ui.resultOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CountryDetailViewModel(
    private val countryClient: CountryClient,
    private val code: String
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<DetailedCountry>>(UiState.Loading)
    val uiState: StateFlow<UiState<DetailedCountry>> = _uiState.asStateFlow()

    init {
        loadCountry()
    }

    fun loadCountry() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            _uiState.value = resultOf {
                countryClient.getCountry(code) ?: throw NoSuchElementException("Country not found")
            }
        }
    }

    class Factory(
        private val countryClient: CountryClient,
        private val code: String
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            @Suppress("UNCHECKED_CAST")
            return CountryDetailViewModel(countryClient, code) as T
        }
    }
}
