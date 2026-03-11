package com.life.drop.data

data class Donor(
    // All properties have a default value.
    // The compiler automatically generates the no-argument constructor needed by Firebase.
    val id: String = "",
    val name: String = "",
    val bloodType: String = "",
    val city: String = "",
    val phone: String? = null
)