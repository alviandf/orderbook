package com.alviandf.mystockapp.data.repository

import com.alviandf.mystockapp.data.remote.WebSocketClient
import com.alviandf.mystockapp.domain.model.Order
import com.alviandf.mystockapp.domain.model.OrderbookEvent
import com.alviandf.mystockapp.domain.model.Summary
import com.alviandf.mystockapp.domain.model.Trade
import com.alviandf.mystockapp.domain.repository.StockRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class StockRepositoryImpl(
    private val wsClient: WebSocketClient
) : StockRepository {

    override fun observe(): Flow<OrderbookEvent> {
        wsClient.connect()
        return wsClient.incomingFlow.map { dto ->
            when (dto.type) {
                "orderbook" -> {
                    val bids = dto.bids.orEmpty().map { Order(it.price, it.quantity) }
                    val asks = dto.asks.orEmpty().map { Order(it.price, it.quantity) }
                    OrderbookEvent.Orderbook(bids, asks)
                }

                "trade" -> {
                    dto.trade?.let {
                        OrderbookEvent.TradeEvent(
                            Trade(
                                it.price,
                                it.quantity,
                                it.side,
                                it.timestamp
                            )
                        )
                    } ?: OrderbookEvent.Empty()
                }
                
                "summary" -> {
                    dto.summary?.let {
                        OrderbookEvent.SummaryEvent(
                            Summary(
                                prev = it.prev,
                                open = it.open,
                                lot = it.lot,
                                chg = it.chg,
                                high = it.high,
                                value = it.valuation,
                                percent = it.percent,
                                low = it.low,
                                avg = it.avg,
                                freq = it.freq,
                                foreignBuy = it.f_buy,
                                foreignSell = it.f_sell
                            )
                        )
                    } ?: OrderbookEvent.Empty()
                }

                else -> {
                    OrderbookEvent.Empty()
                }
            }
        }
    }

    override fun close() {
        wsClient.close()
    }
}