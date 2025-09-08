package com.alviandf.mystockapp.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SummaryDto(
    val prev: Int,
    val open: Int,
    val lot: Int,
    val chg: Int,
    val high: Int,
    @SerialName("val")
    val valuation: Double,
    val percent: Double,
    val low: Int,
    val avg: Double,
    val freq: Int,
    val f_buy: Double,
    val f_sell: Double
)