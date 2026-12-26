package com.shellwoo.kinoguru.shared.account.data.network.model

import com.google.gson.annotations.SerializedName

data class GravatarModel(
    @SerializedName("hash") val hash: String?,
)
