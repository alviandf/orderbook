package com.alviandf.mystockapp.domain.model

sealed class OrderbookEvent {
    data class Orderbook(
        val bids: List<Order>,
        val asks: List<Order>
    ) : OrderbookEvent()

    data class TradeEvent(
        val trade: Trade
    ) : OrderbookEvent()

    data class SummaryEvent(
        val summary: Summary
    ) : OrderbookEvent()
    
    class Empty : OrderbookEvent()
}