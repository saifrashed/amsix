package com.hva.amsix.data.model.response.datapod

import com.google.gson.annotations.SerializedName

data class OneDatapodResponse(
    @SerializedName("userId")
    var userId: String,

    @SerializedName("datapodId")
    var datapodId: String,

    @SerializedName("role_name")
    var roleName: String,

    @SerializedName("datapod")
    var datapod: DatapodResponse,

    @SerializedName("backgroundPhoto")
    var backgroundPhoto: String,
)