package com.mindmatrix.nammakelsa.utils

/**
 * Generic wrapper for repository return values so ViewModels never see Firebase exception types directly.
 */
sealed class AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>()
    data class Error(val message: String, val exception: Throwable? = null) : AppResult<Nothing>()
}
