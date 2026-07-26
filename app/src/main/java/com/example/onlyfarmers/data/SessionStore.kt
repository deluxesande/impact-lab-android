package com.example.onlyfarmers.data

data class BackendSession(
    val userId: String,
    val role: String,
)

object SessionStore {
    @Volatile
    var current: BackendSession? = null
}
