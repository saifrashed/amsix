package com.hva.amsix.data.model.response.datapod

import com.google.gson.annotations.SerializedName
import com.hva.amsix.data.model.response.authentication.UserResponse
import java.util.*

data class DatapodUserResponse(
    @SerializedName("userId")
    var userId: String,

    @SerializedName("datapodId")
    var datapodId: String,

    @SerializedName("role_name")
    var roleName: String,

    @SerializedName("roleExpireDate")
    var roleExpireDate: Date,

    @SerializedName("user")
    var user: UserResponse,
)