package com.shellwoo.kinoguru.app.di

import dagger.Module

@Module(
    includes = [
        AnimationModule::class,
        NavigationBindsModule::class,
        NavigationCiceroneModule::class,
        NetworkModule::class,
        SharedModule::class,
    ]
)
interface AppModule