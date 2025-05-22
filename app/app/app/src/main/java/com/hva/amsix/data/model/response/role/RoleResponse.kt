package com.hva.amsix.data.model.response.role

import com.google.gson.annotations.SerializedName

data class RoleResponse(
    @SerializedName("name")
    var name: String,

    @SerializedName("description")
    var description: String,
)