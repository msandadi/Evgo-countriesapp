package com.example.countriesapp.ui.countries

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.countriesapp.AppDependencies
import com.example.countriesapp.R
import com.example.countriesapp.databinding.ActivityCountryDetailBinding
import com.example.countriesapp.domain.DetailedCountry
import com.example.countriesapp.ui.UiState
import kotlinx.coroutines.launch

class CountryDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCountryDetailBinding

    private val viewModel: CountryDetailViewModel by lazy {
        val code = intent.getStringExtra(EXTRA_COUNTRY_CODE)
            ?: throw IllegalStateException("Missing $EXTRA_COUNTRY_CODE extra")
        ViewModelProvider(
            this,
            CountryDetailViewModel.Factory(AppDependencies.countryClient, code)
        )[CountryDetailViewModel::class.java]
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCountryDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lifecycleScope.launch {
            viewModel.uiState.collect { state ->
                render(state)
            }
        }
    }

    private fun render(state: UiState<DetailedCountry>) {
        binding.progressBar.visibility = if (state is UiState.Loading) View.VISIBLE else View.GONE
        binding.tvError.visibility = if (state is UiState.Error) View.VISIBLE else View.GONE
        binding.contentGroup.visibility = if (state is UiState.Success) View.VISIBLE else View.GONE

        when (state) {
            is UiState.Error -> binding.tvError.text = state.message
            is UiState.Success -> bindCountry(state.data)
            UiState.Loading -> Unit
        }
    }

    private fun bindCountry(country: DetailedCountry) {
        binding.tvEmoji.text = country.emoji
        binding.tvName.text = country.name
        binding.tvCapital.text = getString(R.string.capital_format, country.capital)
        binding.tvCurrency.text = getString(R.string.currency_format, country.currency)
        binding.tvContinent.text = getString(R.string.continent_format, country.continent)
        binding.tvLanguages.text = getString(R.string.languages_format, country.languages.joinToString())
    }

    companion object {
        private const val EXTRA_COUNTRY_CODE = "extra_country_code"

        fun newIntent(context: Context, code: String): Intent {
            return Intent(context, CountryDetailActivity::class.java)
                .putExtra(EXTRA_COUNTRY_CODE, code)
        }
    }
}
