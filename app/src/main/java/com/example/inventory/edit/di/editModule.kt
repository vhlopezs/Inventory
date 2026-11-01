package com.example.inventory.edit.di

import com.example.inventory.edit.data.repository.EditRepositoryImpl
import com.example.inventory.edit.domain.repository.EditRepository
import com.example.inventory.edit.domain.usecase.GetProductByIdUseCase
import com.example.inventory.edit.domain.usecase.UpdateProductUseCase
import com.example.inventory.edit.ui.EditViewModel
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val editModule = module {
    singleOf(::EditRepositoryImpl) { bind<EditRepository>() }

    factoryOf(::GetProductByIdUseCase)
    factoryOf(::UpdateProductUseCase)

    viewModel { (productId: Int) ->
        EditViewModel(
            productId = productId,
            getProductByIdUseCase = get(),
            updateProductUseCase = get()
        )
    }
}