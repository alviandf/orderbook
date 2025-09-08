package com.alviandf.mystockapp.presentation.orderbook

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.alviandf.mystockapp.domain.model.Order
import com.alviandf.mystockapp.domain.model.Summary
import com.alviandf.mystockapp.domain.model.Trade
import com.alviandf.mystockapp.ui.theme.AskRed
import com.alviandf.mystockapp.ui.theme.BidGreen

@Composable
fun OrderBookScreen(state: OrderBookState, onIntent: (OrderBookIntent) -> Unit) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            AppBarSection(state, onIntent)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            StockSummarySection(state)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            OrderBookSection(state)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            RunningTradesSection(state)
        }
    }
}

@Composable
private fun StockSummarySection(state: OrderBookState) {
    AnimatedVisibility(
        visible = state.summary != null,
        enter = fadeIn(animationSpec = tween(500)),
        exit = fadeOut(animationSpec = tween(500))
    ) {
        state.summary?.let { summary ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(animationSpec = tween(300)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Stock Summary",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            SummaryItem("Prev", summary.prev.toString())
                            SummaryItem("Chg", summary.chg.toString(), summary.chg < 0)
                            SummaryItem("%", "${summary.percent}%", summary.percent < 0)
                            SummaryItem("Freq", summary.freq.toString())
                        }
                        
                        Column(modifier = Modifier.weight(1f)) {
                            SummaryItem("Open", summary.open.toString())
                            SummaryItem("High", summary.high.toString())
                            SummaryItem("Low", summary.low.toString())
                            SummaryItem("F Buy", "${summary.foreignBuy} b")
                        }
                        
                        Column(modifier = Modifier.weight(1f)) {
                            SummaryItem("Lot", "${summary.lot} K")
                            SummaryItem("Val", "${summary.value} B")
                            SummaryItem("Avg", summary.avg.toString())
                            SummaryItem("F Sell", "${summary.foreignSell} b")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryItem(label: String, value: String, isNegative: Boolean = false) {
    Row(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.width(50.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = when {
                isNegative -> AskRed
                label == "High" || label == "F Buy" -> BidGreen
                label == "Low" || label == "F Sell" -> AskRed
                else -> MaterialTheme.colorScheme.onSurface
            }
        )
    }
}


@Composable
private fun AppBarSection(state: OrderBookState, onIntent: (OrderBookIntent) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = tween(300)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                "Stock Orderbook",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )


            ConnectionButton(state, onIntent)
        }
    }
}


@Composable
private fun ConnectionButton(state: OrderBookState, onIntent: (OrderBookIntent) -> Unit) {
    Button(
        onClick = {
            if (state.isConnected) onIntent(OrderBookIntent.Stop) else onIntent(OrderBookIntent.Start)
        },
        colors = ButtonDefaults.buttonColors(
            containerColor = animateColorAsState(
                targetValue = if (state.isConnected) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                animationSpec = tween(300)
            ).value
        ),
        modifier = Modifier.animateContentSize(animationSpec = tween(300))
    ) {
        Icon(
            imageVector = if (state.isConnected) Icons.Filled.Info else Icons.Filled.PlayArrow,
            contentDescription = if (state.isConnected) "Disconnect" else "Connect"
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(if (state.isConnected) "Disconnect" else "Connect")
    }
}

@Composable
private fun OrderBookSection(state: OrderBookState) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = tween(300)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Order Book",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))

            OrderBookHeaders()

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))

            OrderBookContent(state)

            Spacer(modifier = Modifier.height(8.dp))
            Divider()
            Spacer(modifier = Modifier.height(8.dp))
            OrderBookTotals(state)
        }
    }
}

@Composable
private fun OrderBookHeaders() {
    Row(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.weight(1f)) {
            Text(
                "Lot",
                modifier = Modifier.weight(0.5f),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Start
            )
            Text(
                "Bid",
                modifier = Modifier.weight(0.5f),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End,
                color = BidGreen
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Row(modifier = Modifier.weight(1f)) {
            Text(
                "Offer",
                modifier = Modifier.weight(0.5f),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Start,
                color = AskRed
            )
            Text(
                "Lot",
                modifier = Modifier.weight(0.5f),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End
            )
        }
    }
}

@Composable
private fun OrderBookContent(state: OrderBookState) {
    val maxRows = 10
    val bids = state.bids.take(maxRows)
    val asks = state.asks.take(maxRows)

    val orderPairs = List(maxRows) { index ->
        val bid = if (index < bids.size) bids[index] else null
        val ask = if (index < asks.size) asks[index] else null
        Pair(bid, ask)
    }

    orderPairs.forEach { (bid, ask) ->
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.weight(1f)) {
                if (bid != null) {
                    OrderBidItemRow(order = bid, isAsk = false)
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Box(modifier = Modifier.weight(1f)) {
                if (ask != null) {
                    OrderAskItemRow(order = ask, isAsk = true)
                }
            }
        }
    }
}

@Composable
private fun OrderBookTotals(state: OrderBookState) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.weight(1f)) {
            Text(
                text = "${state.bids.sumOf { it.quantity }}",
                modifier = Modifier.weight(0.5f),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Start
            )
            Text(
                text = "TOTAL",
                modifier = Modifier.weight(0.5f),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Row(modifier = Modifier.weight(1f)) {
            Text(
                text = "TOTAL",
                modifier = Modifier.weight(0.5f),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Start
            )
            Text(
                text = "${state.asks.sumOf { it.quantity }}",
                modifier = Modifier.weight(0.5f),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End
            )
        }
    }
}


@Composable
private fun RunningTradesSection(state: OrderBookState) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = tween(300)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {

            Text(
                "Running Trades",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))
            Divider()
            Spacer(modifier = Modifier.height(8.dp))

            TradeListHeaders()

            Spacer(modifier = Modifier.height(8.dp))

            TradeListContent(state)
        }
    }
}

@Composable
private fun TradeListHeaders() {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            "Time",
            modifier = Modifier.weight(0.8f),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            "Price",
            modifier = Modifier.weight(0.6f),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            "Action",
            modifier = Modifier.weight(0.5f),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            "Lot",
            modifier = Modifier.weight(0.5f),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun TradeListContent(state: OrderBookState) {
    AnimatedVisibility(
        visible = state.trades.isNotEmpty(),
        enter = fadeIn(animationSpec = tween(300)),
        exit = fadeOut(animationSpec = tween(300))
    ) {
        Column {
            state.trades.forEach { trade ->
                TradeItemRow(trade = trade)
            }
        }
    }

    AnimatedVisibility(
        visible = state.trades.isEmpty(),
        enter = fadeIn(animationSpec = tween(300)),
        exit = fadeOut(animationSpec = tween(300))
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().height(100.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "No trades yet",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
fun OrderBidItemRow(order: Order, isAsk: Boolean) {
    var isHovered by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(
                if (isHovered) {
                    if (isAsk) AskRed.copy(alpha = 0.1f) else BidGreen.copy(alpha = 0.1f)
                } else {
                    MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
                }
            )
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        when (event.type) {
                            PointerEventType.Enter -> isHovered = true
                            PointerEventType.Exit -> isHovered = false
                        }
                    }
                }
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = order.quantity.toString(),
            modifier = Modifier.weight(0.5f),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Start,
            fontWeight = FontWeight.Normal,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
        )

        Text(
            text = order.price.toString(),
            modifier = Modifier.weight(0.5f),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = if (isAsk) TextAlign.Start else TextAlign.End,
            color = if (isAsk) AskRed else BidGreen,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun OrderAskItemRow(order: Order, isAsk: Boolean) {
    var isHovered by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(
                if (isHovered) {
                    if (isAsk) AskRed.copy(alpha = 0.1f) else BidGreen.copy(alpha = 0.1f)
                } else {
                    MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
                }
            )
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        when (event.type) {
                            PointerEventType.Enter -> isHovered = true
                            PointerEventType.Exit -> isHovered = false
                        }
                    }
                }
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = order.price.toString(),
            modifier = Modifier.weight(0.5f),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Start,
            color = AskRed,
            fontWeight = FontWeight.SemiBold
        )

        Text(
            text = order.quantity.toString(),
            modifier = Modifier.weight(0.5f),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.End,
            fontWeight = FontWeight.Normal,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
        )
    }
}

@Composable
fun TradeItemRow(trade: Trade) {
    var isHovered by remember { mutableStateOf(false) }
    val isBuy = trade.side.equals("buy", ignoreCase = true)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(
                if (isHovered) {
                    if (isBuy) BidGreen.copy(alpha = 0.1f) else AskRed.copy(alpha = 0.1f)
                } else {
                    MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
                }
            )
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        when (event.type) {
                            PointerEventType.Enter -> isHovered = true
                            PointerEventType.Exit -> isHovered = false
                        }
                    }
                }
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = formatTimestamp(trade.timestamp),
            modifier = Modifier.weight(0.8f),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            textAlign = TextAlign.Start
        )

        Text(
            text = trade.price.toString(),
            modifier = Modifier.weight(0.6f),
            style = MaterialTheme.typography.bodyMedium,
            color = if (isBuy) BidGreen else AskRed,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Start
        )

        Text(
            text = if (isBuy) "Buy" else "Sell",
            modifier = Modifier.weight(0.5f),
            style = MaterialTheme.typography.bodyMedium,
            color = if (isBuy) BidGreen else AskRed,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Start
        )

        Text(
            text = trade.quantity.toString(),
            modifier = Modifier.weight(0.5f),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.End
        )
    }
}

private fun formatTimestamp(timestamp: Long): String {
    val hours = (timestamp / 3600) % 24
    val minutes = (timestamp / 60) % 60
    val seconds = timestamp % 60
    return String.format("%02d:%02d:%02d", hours, minutes, seconds)
}
