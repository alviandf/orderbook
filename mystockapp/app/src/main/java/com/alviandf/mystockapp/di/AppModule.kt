package com.alviandf.mystockapp.di

import com.alviandf.mystockapp.data.remote.WebSocketClient
import com.alviandf.mystockapp.data.repository.StockRepositoryImpl
import com.alviandf.mystockapp.domain.usecase.ObserveStockUseCase
import com.alviandf.mystockapp.domain.repository.StockRepository
import com.alviandf.mystockapp.domain.usecase.CloseStockUseCase
import com.alviandf.mystockapp.presentation.orderbook.OrderBookViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module


private const val DEFAULT_WS_URL = "ws://10.0.2.2:8080/ws"

val appModule = module {
    single { WebSocketClient(DEFAULT_WS_URL) }

    single<StockRepository> { StockRepositoryImpl(get()) }

    factory { ObserveStockUseCase(get()) }
    factory { CloseStockUseCase(get()) }

    viewModel { OrderBookViewModel(get(), get()) }
}
