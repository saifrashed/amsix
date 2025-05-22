package com.hva.amsix.data.model.response.authentication

import com.google.gson.annotations.SerializedName

data class UserResponse(
    @SerializedName("id")
    var id: String,

    @SerializedName("firstName")
    var firstName: String,

    @SerializedName("lastName")
    var lastName: String,

    @SerializedName("email")
    var email: String,

    @SerializedName("zip")
    var zip: String,

    @SerializedName("city")
    var city: String,

    @SerializedName("state")
    var state: String,

    @SerializedName("profilePicture")
    var profilePicture: String,
)