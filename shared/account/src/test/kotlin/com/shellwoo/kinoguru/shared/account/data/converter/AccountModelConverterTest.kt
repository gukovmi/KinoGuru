package com.shellwoo.kinoguru.shared.account.data.converter

import com.shellwoo.kinoguru.shared.account.data.network.model.AccountModel
import com.shellwoo.kinoguru.shared.account.data.network.model.AvatarModel
import com.shellwoo.kinoguru.shared.account.data.network.model.GravatarModel
import com.shellwoo.kinoguru.shared.account.data.network.model.TmdbAvatarModel
import com.shellwoo.kinoguru.shared.account.domain.entity.Account
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class AccountModelConverterTest {

    private companion object {
        const val ID = 123
        const val USERNAME = "username"
        const val NAME = "name"
    }

    private val converter = AccountModelConverter()

    @Test
    fun `to entity, avatar has tmdb avatar path EXPECT account with tmdb avatar url`() {
        val model = createAccountModel(
            avatar = AvatarModel(
                gravatar = GravatarModel(hash = "gravatar_hash"),
                tmdb = TmdbAvatarModel(avatarPath = "/avatar.png"),
            ),
        )
        val expected = Account(
            id = ID,
            username = USERNAME,
            name = NAME,
            avatarUrl = "https://image.tmdb.org/t/p/w150/avatar.png",
        )

        val actual = converter.toEntity(model)

        assertEquals(expected, actual)
    }

    @Test
    fun `to entity, avatar has only gravatar hash EXPECT account with gravatar avatar url`() {
        val model = createAccountModel(
            avatar = AvatarModel(
                gravatar = GravatarModel(hash = "gravatar_hash"),
                tmdb = TmdbAvatarModel(avatarPath = null),
            ),
        )
        val expected = Account(
            id = ID,
            username = USERNAME,
            name = NAME,
            avatarUrl = "https://secure.gravatar.com/avatar/gravatar_hash.jpg",
        )

        val actual = converter.toEntity(model)

        assertEquals(expected, actual)
    }

    @Test
    fun `to entity, avatar does not have tmdb avatar path and gravatar hash EXPECT account with null avatar url`() {
        val model = createAccountModel(
            avatar = AvatarModel(
                gravatar = GravatarModel(hash = ""),
                tmdb = null,
            ),
        )
        val expected = Account(
            id = ID,
            username = USERNAME,
            name = NAME,
            avatarUrl = null,
        )

        val actual = converter.toEntity(model)

        assertEquals(expected, actual)
    }

    @Test
    fun `to entity, avatar is null EXPECT account with null avatar url`() {
        val model = createAccountModel(avatar = null)
        val expected = Account(
            id = ID,
            username = USERNAME,
            name = NAME,
            avatarUrl = null,
        )

        val actual = converter.toEntity(model)

        assertEquals(expected, actual)
    }

    @Test
    fun `to entity, name is empty EXPECT account with null name`() {
        val model = createAccountModel(avatar = null, name = "")
        val expected = Account(
            id = ID,
            username = USERNAME,
            name = null,
            avatarUrl = null,
        )

        val actual = converter.toEntity(model)

        assertEquals(expected, actual)
    }

    private fun createAccountModel(
        avatar: AvatarModel?,
        name: String? = NAME,
    ): AccountModel =
        AccountModel(
            avatar = avatar,
            id = ID,
            includeAdult = false,
            iso6391 = "en",
            iso31661 = "US",
            name = name,
            username = USERNAME,
        )
}
