package com.shellwoo.kinoguru.shared.account.data.network.model

import com.google.gson.annotations.SerializedName

data class AccountModel(
    @SerializedName("avatar") val avatar: AvatarModel?,
    @SerializedName("id") val id: Int,
    @SerializedName("include_adult") val includeAdult: Boolean,
    @SerializedName("iso_639_1") val iso6391: String,
    @SerializedName("iso_3166_1") val iso31661: String,
    @SerializedName("name") val name: String?,
    @SerializedName("username") val username: String,
)
