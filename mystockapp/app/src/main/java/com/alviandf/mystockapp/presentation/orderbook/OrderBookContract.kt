package com.alviandf.mystockapp.presentation.orderbook

import com.alviandf.mystockapp.domain.model.Order
import com.alviandf.mystockapp.domain.model.Summary
import com.alviandf.mystockapp.domain.model.Trade

sealed class OrderBookIntent {
    object Start : OrderBookIntent()
    object Stop : OrderBookIntent()
}

data class OrderBookState(
    val bids: List<Order> = emptyList(),
    val asks: List<Order> = emptyList(),
    val trades: List<Trade> = emptyList(),
    val summary: Summary? = null,
    val isConnected: Boolean = false
)

sealed class OrderBookEffect {
    data class ShowError(val message: String) : OrderBookEffect()
}
