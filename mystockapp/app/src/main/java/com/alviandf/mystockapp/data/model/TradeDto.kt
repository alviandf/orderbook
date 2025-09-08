package com.alviandf.mystockapp.data.model

import kotlinx.serialization.Serializable

@Serializable
data class TradeDto(
    val price: Int,
    val quantity: Int,
    val side: String,
    val timestamp: Long
)
