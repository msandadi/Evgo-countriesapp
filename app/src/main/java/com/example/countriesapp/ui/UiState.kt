package com.example.countriesapp.ui

import android.util.Log
import kotlinx.coroutines.CancellationException
import java.io.IOException
import java.net.UnknownHostException

private const val TAG = "UiState"

sealed class UiState<out T> {
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}

suspend fun <T> resultOf(block: suspend () -> T): UiState<T> {
    return try {
        UiState.Success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "resultOf failed", e)
        UiState.Error(e.toUserMessage())
    }
}

private fun Exception.toUserMessage(): String = when (this) {
    is UnknownHostException -> "No internet connection. Please check your network and try again."
    is IOException -> "Network error. Please try again."
    is NoSuchElementException -> message ?: "Not found."
    else -> "Something went wrong. Please try again."
}
