package com.shellwoo.kinoguru.shared.session.data.network.model

import com.google.gson.annotations.SerializedName

data class CreateSessionRequestModel(
    @SerializedName("access_token") val accessToken: String,
)
