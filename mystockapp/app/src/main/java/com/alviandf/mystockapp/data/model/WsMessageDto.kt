package com.alviandf.mystockapp.data.model

import kotlinx.serialization.Serializable

@Serializable
data class WsMessageDto(
    val type: String,
    val bids: List<OrderDto>? = null,
    val asks: List<OrderDto>? = null,
    val trade: TradeDto? = null,
    val summary: SummaryDto? = null
)