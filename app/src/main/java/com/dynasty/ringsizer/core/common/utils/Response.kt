package com.dynasty.ringsizer.core.common.utils

sealed interface Response<out T> {
    data object Loading : Response<Nothing>
    data class Success<out T>(val data: T) : Response<T>
    data class Error(val e: String) : Response<Nothing>
}