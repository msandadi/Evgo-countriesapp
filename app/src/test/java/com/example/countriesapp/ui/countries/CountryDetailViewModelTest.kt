package com.example.countriesapp.ui.countries

import com.example.countriesapp.domain.DetailedCountry
import com.example.countriesapp.domain.FakeCountryClient
import com.example.countriesapp.ui.UiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
class CountryDetailViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    private val germany = DetailedCountry(
        code = "DE",
        name = "Germany",
        emoji = "",
        capital = "Berlin",
        currency = "EUR",
        languages = listOf("German"),
        continent = "Europe"
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loads country detail successfully on init`() = runTest {
        val viewModel = CountryDetailViewModel(FakeCountryClient(country = germany), code = "DE")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is UiState.Success)
        assertEquals(germany, (state as UiState.Success).data)
    }

    @Test
    fun `emits error when country is not found`() = runTest {
        val viewModel = CountryDetailViewModel(FakeCountryClient(country = null), code = "XX")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is UiState.Error)
        assertEquals("Country not found", (state as UiState.Error).message)
    }

    @Test
    fun `emits error on network failure`() = runTest {
        val viewModel = CountryDetailViewModel(
            FakeCountryClient(countryError = IOException("boom")),
            code = "DE"
        )
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value is UiState.Error)
    }
}
