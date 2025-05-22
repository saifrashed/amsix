package com.hva.amsix.data.model.response.datapod

import com.google.gson.annotations.SerializedName

data class UpdateDatapodUserResponse(
    @SerializedName("datapodId")
    var datapodId: Int,

    @SerializedName("userId")
    var userId: Int,

    @SerializedName("role_name")
    var role_name: String,
)