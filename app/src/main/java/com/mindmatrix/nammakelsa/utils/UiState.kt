package com.mindmatrix.nammakelsa.utils

/**
 * Reusable tri-state for async screen data to handle loading, success, and error states.
 */
sealed class UiState<out T> {
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}
