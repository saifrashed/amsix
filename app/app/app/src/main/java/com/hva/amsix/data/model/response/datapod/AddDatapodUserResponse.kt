package com.hva.amsix.data.model.response.datapod

import com.google.gson.annotations.SerializedName

data class AddDatapodUserResponse(
    @SerializedName("datapodId")
    var datapodId: Int,

    @SerializedName("userId")
    var userId: Int,

    @SerializedName("role_name")
    var role_name: String,
)