package com.hva.amsix.data.model.response.item

import com.google.gson.annotations.SerializedName

data class ItemResponse(
    @SerializedName("id")
    var id: Int,

    @SerializedName("filename")
    var filename: String,

    @SerializedName("mimetype")
    var mimetype: String,

    @SerializedName("storageService")
    var storageService: String,

    @SerializedName("fileId")
    var fileId: String,

    @SerializedName("fileUrl")
    var fileUrl: String,

    @SerializedName("datapodId")
    var datapodId: Int,
)