package com.alviandf.mystockapp.domain.usecase

import com.alviandf.mystockapp.domain.model.OrderbookEvent
import com.alviandf.mystockapp.domain.repository.StockRepository
import kotlinx.coroutines.flow.Flow

class ObserveStockUseCase(private val repo: StockRepository) {
    operator fun invoke(): Flow<OrderbookEvent> = repo.observe()
}