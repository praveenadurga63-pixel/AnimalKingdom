package com.animal.kingdom.data

sealed class APIResponse<out T> {
    object Progress : APIResponse<Nothing>()
    data class Success<T>(val data: T) : APIResponse<T>()
    data class  Error(val message: String): APIResponse<Nothing>()
}