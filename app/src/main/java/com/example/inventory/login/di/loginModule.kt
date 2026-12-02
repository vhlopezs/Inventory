package com.example.inventory.login.di

import com.example.inventory.login.data.repository.AuthRepositoryImpl
import com.example.inventory.login.domain.repository.AuthRepository
import com.example.inventory.login.domain.usecase.LoginUseCase
import com.example.inventory.login.domain.usecase.ObserveAuthStateUseCase
import com.example.inventory.login.domain.usecase.SingUpUseCase
import com.example.inventory.login.ui.LoginViewModel
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val loginModule = module {
    singleOf(::AuthRepositoryImpl) { bind<AuthRepository>() }

    factoryOf(::LoginUseCase)
    factoryOf(::SingUpUseCase)
    factoryOf(::ObserveAuthStateUseCase)

    viewModelOf(::LoginViewModel)
}