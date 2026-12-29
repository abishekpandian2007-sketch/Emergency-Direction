package com.team.emergencydirection.core.result

/**
 * Sealed AppResult wrapper for Clean Architecture state boundaries.
 */
sealed class AppResult<out T> {
    data class Success<out T>(val data: T) : AppResult<T>()
    data class Error(val exception: Throwable, val message: String? = exception.message) : AppResult<Nothing>()
    object Loading : AppResult<Nothing>()
}
