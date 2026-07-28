package com.example.countriesapp.ui.countries

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.countriesapp.R
import com.example.countriesapp.domain.SimpleCountry
import com.example.countriesapp.ui.UiState

@Composable
fun CountriesListScreen(
    viewModel: CountriesViewModel,
    onCountryClick: (SimpleCountry) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    CountriesListContent(
        uiState = uiState,
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onCountryClick = onCountryClick,
        modifier = modifier
    )
}

@Composable
fun CountriesListContent(
    uiState: UiState<List<SimpleCountry>>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onCountryClick: (SimpleCountry) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            placeholder = { Text(stringResource(R.string.search_countries)) },
            singleLine = true
        )

        when (uiState) {
            is UiState.Loading -> {
                CenteredMessage { CircularProgressIndicator() }
            }

            is UiState.Error -> {
                CenteredMessage { Text(text = uiState.message) }
            }

            is UiState.Success -> {
                if (uiState.data.isEmpty()) {
                    CenteredMessage { Text(stringResource(R.string.no_countries_found)) }
                } else {
                    LazyColumn {
                        items(uiState.data, key = { it.code }) { country ->
                            CountryRow(
                                country = country,
                                onClick = { onCountryClick(country) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CenteredMessage(content: @Composable () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        content()
    }
}

@Composable
private fun CountryRow(country: SimpleCountry, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = country.emoji, style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(text = country.name, style = MaterialTheme.typography.bodyLarge)
            Text(text = country.capital, style = MaterialTheme.typography.bodySmall)
        }
    }
}
