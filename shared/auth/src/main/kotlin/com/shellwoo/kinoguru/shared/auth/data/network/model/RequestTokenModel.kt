package com.shellwoo.kinoguru.shared.auth.data.network.model

import com.google.gson.annotations.SerializedName

data class RequestTokenModel(
    @SerializedName("request_token") val requestToken: String,
)
