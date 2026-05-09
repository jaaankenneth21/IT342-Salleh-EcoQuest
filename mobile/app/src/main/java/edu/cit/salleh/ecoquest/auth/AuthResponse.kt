package edu.cit.salleh.ecoquest.auth

data class AuthResponse(
    val token: String,
    val name: String,
    val email: String,
    val points: Int
)