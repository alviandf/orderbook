package com.alviandf.mystockapp.domain.model

data class Summary(
    val prev: Int,
    val open: Int,
    val lot: Int,
    val chg: Int,
    val high: Int,
    val value: Double,
    val percent: Double,
    val low: Int,
    val avg: Double,
    val freq: Int,
    val foreignBuy: Double,
    val foreignSell: Double
)