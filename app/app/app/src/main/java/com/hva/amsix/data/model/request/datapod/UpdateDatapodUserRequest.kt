package com.hva.amsix.data.model.request.datapod

import java.util.*

class UpdateDatapodUserRequest(
    val userId: Int,
    val role_name: String,
    val expiration_date: Date?
)