package com.hva.amsix.data.model.response.datapod

import com.google.gson.annotations.SerializedName
import com.hva.amsix.data.model.response.item.ItemResponse

data class DatapodResponse(
    @SerializedName("id")
    var id: String,

    @SerializedName("title")
    var title: String,

    @SerializedName("description")
    var description: String,

    @SerializedName("created_at")
    var createdAt: String,

    @SerializedName("updated_at")
    var updatedAt: String,

    @SerializedName("items")
    var items: ArrayList<ItemResponse>,

    @SerializedName("backgroundPhoto")
    var backgroundPhoto: String,
)