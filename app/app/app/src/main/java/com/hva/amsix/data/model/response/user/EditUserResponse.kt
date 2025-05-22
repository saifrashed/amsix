package com.hva.amsix.data.model.response.user

import com.google.gson.annotations.SerializedName

data class EditUserResponse(
    @SerializedName("access_token") val accessToken: String,
)