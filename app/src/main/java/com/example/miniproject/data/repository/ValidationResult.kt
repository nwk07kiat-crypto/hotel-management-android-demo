package com.example.miniproject.data.repository

data class ValidationResult(
    val isValid: Boolean,
    val errorMessage: String? = null
) {
    companion object {
        val Success = ValidationResult(isValid = true, errorMessage = null)
        fun error(message: String) = ValidationResult(isValid = false, errorMessage = message)
    }
}
