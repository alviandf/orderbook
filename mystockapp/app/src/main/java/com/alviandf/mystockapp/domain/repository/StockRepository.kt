package com.alviandf.mystockapp.domain.repository

import com.alviandf.mystockapp.domain.model.OrderbookEvent
import kotlinx.coroutines.flow.Flow

interface StockRepository {
    fun observe(): Flow<OrderbookEvent>
    fun close()
}