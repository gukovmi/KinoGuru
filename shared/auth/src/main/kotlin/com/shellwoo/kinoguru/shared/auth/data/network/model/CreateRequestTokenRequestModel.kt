package com.shellwoo.kinoguru.shared.auth.data.network.model

import com.google.gson.annotations.SerializedName

data class CreateRequestTokenRequestModel(
    @SerializedName("redirect_to") val redirectTo: String,
)
