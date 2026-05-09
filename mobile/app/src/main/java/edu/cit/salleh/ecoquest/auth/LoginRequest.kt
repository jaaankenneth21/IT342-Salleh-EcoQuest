package edu.cit.salleh.ecoquest.auth

data class LoginRequest(
    val email: String,
    val password: String
)