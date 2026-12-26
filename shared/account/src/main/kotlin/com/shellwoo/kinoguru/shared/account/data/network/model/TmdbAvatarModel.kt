package com.shellwoo.kinoguru.shared.account.data.network.model

import com.google.gson.annotations.SerializedName

data class TmdbAvatarModel(
    @SerializedName("avatar_path") val avatarPath: String?,
)
