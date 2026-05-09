package edu.cit.salleh.ecoquest.auth

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String
)