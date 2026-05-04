package com.mindmatrix.nammakelsa.utils

import android.util.Patterns

/**
 * Singleton object for input validation.
 * Functions return null if valid, or an error message String if invalid.
 */
object Validators {

    fun validateName(name: String): String? {
        return when {
            name.isBlank() -> "Name is required"
            name.length < 2 -> "Name must be at least 2 characters"
            name.length > 50 -> "Name must be less than 50 characters"
            else -> null
        }
    }

    fun validateDailyRate(input: String): String? {
        return when {
            input.isBlank() -> "Daily rate is required"
            input.toIntOrNull() == null -> "Rate must be a valid number"
            input.toInt() !in 1..99999 -> "Rate must be between 1 and 99,999"
            else -> null
        }
    }

    fun validatePhone(phone: String): String? {
        val digitsOnly = phone.filter { it.isDigit() }
        return when {
            phone.isBlank() -> "Phone number is required"
            digitsOnly.length < 10 -> "Phone number must be at least 10 digits"
            else -> null
        }
    }

    fun validateLocation(location: String): String? {
        return when {
            location.isBlank() -> "Location is required"
            location.length < 2 -> "Location must be at least 2 characters"
            else -> null
        }
    }

    fun validateEmail(email: String): String? {
        return when {
            email.isBlank() -> "Email is required"
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Please enter a valid email address"
            else -> null
        }
    }

    fun validatePassword(password: String): String? {
        return when {
            password.isBlank() -> "Password is required"
            password.length < 6 -> "Password must be at least 6 characters"
            else -> null
        }
    }
}
