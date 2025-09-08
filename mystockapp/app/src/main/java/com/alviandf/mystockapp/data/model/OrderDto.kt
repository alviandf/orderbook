package com.alviandf.mystockapp.data.model

import kotlinx.serialization.Serializable

@Serializable
data class OrderDto(
    val price: Int,
    val quantity: Int
)