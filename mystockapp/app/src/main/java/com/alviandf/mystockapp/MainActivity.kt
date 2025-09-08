package com.alviandf.mystockapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.alviandf.mystockapp.presentation.orderbook.OrderBookScreen
import com.alviandf.mystockapp.presentation.orderbook.OrderBookViewModel
import com.alviandf.mystockapp.ui.theme.MyStockAppTheme
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : ComponentActivity() {

    private val vm: OrderBookViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyStockAppTheme {
                val state by vm.state.collectAsState()
                OrderBookScreen(state = state, onIntent = { vm.process(it) })
            }
        }
    }
}
