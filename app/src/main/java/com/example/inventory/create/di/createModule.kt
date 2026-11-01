package com.example.inventory.create.di

import com.example.inventory.create.data.repository.CreateRepositoryImpl
import com.example.inventory.create.domain.repository.CreateRepository
import com.example.inventory.create.domain.usecase.CreateProductUseCase
import com.example.inventory.create.ui.CreateViewModel
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val createModule = module {
    singleOf(::CreateRepositoryImpl) { bind<CreateRepository>() }

    factoryOf(::CreateProductUseCase)

    viewModelOf(::CreateViewModel)
}