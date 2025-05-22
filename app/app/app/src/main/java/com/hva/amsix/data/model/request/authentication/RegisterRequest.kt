package com.hva.amsix.data.model.request.authentication

class RegisterRequest(
    val email: String,
    val password: String,
    val confirmPassword: String
)