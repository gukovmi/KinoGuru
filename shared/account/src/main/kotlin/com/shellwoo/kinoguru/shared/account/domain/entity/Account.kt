package com.shellwoo.kinoguru.shared.account.domain.entity

data class Account(
    val id: Int,
    val username: String,
    val name: String?,
    val avatarUrl: String?,
)
