package com.example.inventory.detail.di

import com.example.inventory.detail.data.repository.DetailRepositoryImpl
import com.example.inventory.detail.domain.repository.DetailRepository
import com.example.inventory.detail.domain.usecase.DeleteProductUseCase
import com.example.inventory.detail.domain.usecase.ObserveProductByIdUseCase
import com.example.inventory.detail.ui.DetailViewModel
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val detailModule = module {
    singleOf(::DetailRepositoryImpl) { bind<DetailRepository>() }

    factoryOf(::ObserveProductByIdUseCase)
    factoryOf(::DeleteProductUseCase)

    viewModel { (productId: Int) ->
        DetailViewModel(
            productId = productId,
            observeProductByIdUseCase = get(),
            deleteProductUseCase = get()
        )
    }
}