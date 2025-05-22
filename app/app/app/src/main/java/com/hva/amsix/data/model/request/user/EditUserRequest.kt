package com.hva.amsix.data.model.request.user

class EditUserRequest(
    val firstName: String,
    val lastName: String,
    val zip: String,
    val city: String,
    val state: String
)