package com.shellwoo.kinoguru.shared.account.data.network.model

import com.google.gson.annotations.SerializedName

data class AvatarModel(
    @SerializedName("gravatar") val gravatar: GravatarModel?,
    @SerializedName("tmdb") val tmdb: TmdbAvatarModel?,
)
