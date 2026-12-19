package com.example.miniproject.data.repository

data class ValidationResult(
    val isValid: Boolean,
    val errorMessage: String? = null,
    val entityId: Long? = null
) {
    companion object {
        val Success = ValidationResult(isValid = true, errorMessage = null)
        fun success(entityId: Long) = ValidationResult(isValid = true, errorMessage = null, entityId = entityId)
        fun error(message: String) = ValidationResult(isValid = false, errorMessage = message)
    }
}
