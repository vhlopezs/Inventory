package com.example.inventory.account.di

import com.example.inventory.account.ui.AccountViewModel
import com.example.inventory.login.domain.usecase.GetCurrentUserUseCase
import com.example.inventory.login.domain.usecase.LogoutUseCase
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val logoutModule = module {
    factoryOf(::GetCurrentUserUseCase)
    factoryOf(::LogoutUseCase)

    viewModelOf(::AccountViewModel)
}