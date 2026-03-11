package com.life.drop.data

/**
 * Data class for the authenticated user.
 */
data class User(
    val uid: String = "",
    val displayName: String? = null,
    val email: String? = null
)