package com.hva.amsix.data.model.response.authentication

import com.google.gson.annotations.SerializedName

data class UserByEmailResponse(
    @SerializedName("access_token") val accessToken: String,
)