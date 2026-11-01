package com.example.inventory.home.di

import com.example.inventory.home.data.repository.HomeRepositoryImpl
import com.example.inventory.home.domain.repository.HomeRepository
import com.example.inventory.home.domain.usecase.GetProductsUseCase
import com.example.inventory.home.domain.usecase.ObserveProductsUseCase
import com.example.inventory.home.ui.HomeViewModel
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val homeModule = module {
    singleOf(::HomeRepositoryImpl) { bind<HomeRepository>() }

    factoryOf(::ObserveProductsUseCase)
    factoryOf(::GetProductsUseCase)

    viewModelOf(::HomeViewModel)
}