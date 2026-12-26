package com.shellwoo.kinoguru.app.di

import com.shellwoo.kinoguru.shared.account.di.AccountDataModule
import com.shellwoo.kinoguru.shared.auth.di.AuthDataModule
import com.shellwoo.kinoguru.shared.error.di.ErrorModule
import com.shellwoo.kinoguru.shared.language.di.LanguageDataModule
import com.shellwoo.kinoguru.shared.session.di.SessionDataModule
import com.shellwoo.kinoguru.shared.theme.di.ThemeDataModule
import com.shellwoo.kinoguru.shared.user.di.UserDataModule
import dagger.Module

@Module(
    includes = [
        AccountDataModule::class,
        AuthDataModule::class,
        ErrorModule::class,
        LanguageDataModule::class,
        SessionDataModule::class,
        ThemeDataModule::class,
        UserDataModule::class,
    ]
)
interface SharedModule
