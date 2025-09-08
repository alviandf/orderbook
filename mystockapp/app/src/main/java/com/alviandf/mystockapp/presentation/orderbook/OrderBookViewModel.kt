package com.alviandf.mystockapp.presentation.orderbook

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alviandf.mystockapp.domain.model.OrderbookEvent
import com.alviandf.mystockapp.domain.usecase.CloseStockUseCase
import com.alviandf.mystockapp.domain.usecase.ObserveStockUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow

class OrderBookViewModel(
    private val observeUseCase: ObserveStockUseCase,
    private val closeUseCase: CloseStockUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(OrderBookState())
    val state: StateFlow<OrderBookState> = _state

    private val _effects = Channel<OrderBookEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    private var observingJobLaunched = false

    fun process(intent: OrderBookIntent) {
        when (intent) {
            OrderBookIntent.Start -> start()
            OrderBookIntent.Stop -> stop()
        }
    }

    private fun start() {
        if (observingJobLaunched) return
        _state.value = _state.value.copy(isConnected = true)
        observeUseCase().onEach { event ->
            when (event) {
                is OrderbookEvent.Orderbook -> {
                    _state.value = _state.value.copy(
                        bids = event.bids.sortedByDescending { it.price },
                        asks = event.asks.sortedBy { it.price }
                    )
                }
                is OrderbookEvent.TradeEvent -> {
                    val newTrades = listOf(event.trade) + _state.value.trades
                    _state.value = _state.value.copy(trades = newTrades.take(10))
                }
                is OrderbookEvent.SummaryEvent -> {
                    _state.value = _state.value.copy(summary = event.summary)
                }
                else -> {
                }
            }
        }.launchIn(viewModelScope)
        observingJobLaunched = true
    }

    private fun stop() {
        _state.value = _state.value.copy(isConnected = false)
        try {
            closeUseCase.invoke()
            Log.d("OrderBookViewModel", "WebSocket close called successfully")
        } catch (e: Exception) {
            Log.e("OrderBookViewModel", "Error closing WebSocket: ${e.message}")
        }
        observingJobLaunched = false
    }
}
