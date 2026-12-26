package com.shellwoo.kinoguru.shared.auth.data.network.model

import com.google.gson.annotations.SerializedName

data class AccessTokenModel(
    @SerializedName("access_token") val accessToken: String,
)
