package com.example.countriesapp.ui.countries

import com.example.countriesapp.domain.FakeCountryClient
import com.example.countriesapp.domain.SimpleCountry
import com.example.countriesapp.ui.UiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class CountriesViewModelTest {

    private val dispatcher = StandardTestDispatcher()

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

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loads countries successfully on init`() = runTest {
        val viewModel = CountriesViewModel(FakeCountryClient(countries = allCountries))
        backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is UiState.Success)
        assertEquals(allCountries, (state as UiState.Success).data)
    }

    @Test
    fun `emits error state when fetch fails`() = runTest {
        val viewModel = CountriesViewModel(FakeCountryClient(countriesError = IOException("boom")))
        backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value is UiState.Error)
    }

    @Test
    fun `filters by name case-insensitively`() = runTest {
        val viewModel = CountriesViewModel(FakeCountryClient(countries = allCountries))
        backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()

        viewModel.onSearchQueryChange("germ")
        advanceUntilIdle()

        val state = viewModel.uiState.value as UiState.Success
        assertEquals(listOf(germany), state.data)
    }

    @Test
    fun `filters by capital`() = runTest {
        val viewModel = CountriesViewModel(FakeCountryClient(countries = allCountries))
        backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()

        viewModel.onSearchQueryChange("paris")
        advanceUntilIdle()

        val state = viewModel.uiState.value as UiState.Success
        assertEquals(listOf(france), state.data)
    }

    @Test
    fun `filters by currency and can match multiple countries`() = runTest {
        val viewModel = CountriesViewModel(FakeCountryClient(countries = allCountries))
        backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()

        viewModel.onSearchQueryChange("eur")
        advanceUntilIdle()

        val state = viewModel.uiState.value as UiState.Success
        assertEquals(listOf(germany, france), state.data)
    }

    @Test
    fun `blank query returns the full unfiltered list`() = runTest {
        val viewModel = CountriesViewModel(FakeCountryClient(countries = allCountries))
        backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()

        viewModel.onSearchQueryChange("   ")
        advanceUntilIdle()

        val state = viewModel.uiState.value as UiState.Success
        assertEquals(allCountries, state.data)
    }

    @Test
    fun `clearing search after filtering restores the full list`() = runTest {
        val viewModel = CountriesViewModel(FakeCountryClient(countries = allCountries))
        backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()

        viewModel.onSearchQueryChange("germ")
        advanceUntilIdle()
        assertEquals(listOf(germany), (viewModel.uiState.value as UiState.Success).data)

        viewModel.onSearchQueryChange("")
        advanceUntilIdle()

        val state = viewModel.uiState.value as UiState.Success
        assertEquals(allCountries, state.data)
    }

    @Test
    fun `gibberish query returns empty list`() = runTest {
        val viewModel = CountriesViewModel(FakeCountryClient(countries = allCountries))
        backgroundScope.launch { viewModel.uiState.collect {} }
        advanceUntilIdle()

        viewModel.onSearchQueryChange("zzz")
        advanceUntilIdle()

        val state = viewModel.uiState.value as UiState.Success
        assertTrue(state.data.isEmpty())
    }
}
