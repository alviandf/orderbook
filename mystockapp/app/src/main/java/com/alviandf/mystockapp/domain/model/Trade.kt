package com.alviandf.mystockapp.domain.model

data class Trade(val price: Int, val quantity: Int, val side: String, val timestamp: Long)
