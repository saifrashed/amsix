package com.hva.amsix.data.model.request.item

class AddItemRequest(
    val filename: String,
    val mimetype: String,
    val dataURI: String,
    val datapodId: Int,
)