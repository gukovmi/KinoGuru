package com.shellwoo.kinoguru.shared.account.data.converter

import com.shellwoo.kinoguru.core.ktx.replaceFromEmptyToNull
import com.shellwoo.kinoguru.shared.account.data.network.model.AccountModel
import com.shellwoo.kinoguru.shared.account.data.network.model.AvatarModel
import com.shellwoo.kinoguru.shared.account.domain.entity.Account
import javax.inject.Inject

class AccountModelConverter @Inject constructor() {

    private companion object {
        const val THE_MOVIE_DB_AVATAR_URL = "https://image.tmdb.org/t/p/w150"
        const val GRAVATAR_URL = "https://secure.gravatar.com/avatar/"
    }

    fun toEntity(model: AccountModel): Account =
        Account(
            id = model.id,
            username = model.username,
            name = model.name.replaceFromEmptyToNull(),
            avatarUrl = getAvatarUrl(model.avatar),
        )

    private fun getAvatarUrl(avatar: AvatarModel?): String? =
        avatar?.tmdb?.avatarPath?.replaceFromEmptyToNull()?.let { "$THE_MOVIE_DB_AVATAR_URL$it" }
            ?: avatar?.gravatar?.hash?.replaceFromEmptyToNull()?.let { "$GRAVATAR_URL$it.jpg" }
}
