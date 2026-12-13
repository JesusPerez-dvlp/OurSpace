package com.example.ourspace.data.model

enum class UserRole {
    DAVID,
    SAHO,
    UNAUTHORIZED
}

data class UserSession(
    val uid: String,
    val email: String,
    val role: UserRole
)