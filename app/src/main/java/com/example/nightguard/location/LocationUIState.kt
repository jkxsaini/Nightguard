// location/LocationUIState.kt
package com.example.nightguard.location

data class LocationUIState(
    val latitude: Double? = null,
    val longitude: Double? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)