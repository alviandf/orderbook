package handlers

import (
	"log"
	"math/rand"
	"net/http"
	"time"

	"orderbook-ws/models"
	"orderbook-ws/utils"

	"github.com/gin-gonic/gin"
	"github.com/gorilla/websocket"
)

var upgrader = websocket.Upgrader{
	CheckOrigin: func(r *http.Request) bool { return true },
}

func generateOrders(basePrice int, count int, isBid bool) []models.Order {
	orders := make([]models.Order, count)
	for i := 0; i < count; i++ {
		price := basePrice
		if isBid {
			price = basePrice - i
		} else {
			price = basePrice + i + 1
		}
		price += rand.Intn(3) - 1
		orders[i] = models.Order{
			Price:    price,
			Quantity: rand.Intn(20) + 1,
		}
	}
	return orders
}

func WsHandler(c *gin.Context) {
	conn, err := upgrader.Upgrade(c.Writer, c.Request, nil)
	if err != nil {
		log.Println("Upgrade error:", err)
		return
	}
	defer conn.Close()

	rand.Seed(time.Now().UnixNano())

	prev := 11400
	open := 11100
	high := 11500
	low := 11100
	freq := 1104
	totalVal := 18.2
	totalQty := 16000
	totalBuy := 4.8
	totalSell := 1.2

	basePrice := 11300

	for {
		bids := generateOrders(basePrice, 10, true)
		asks := generateOrders(basePrice, 10, false)

		orderbookMsg := models.Message{
			Type: "orderbook",
			Bids: bids,
			Asks: asks,
		}

		tradePrice := basePrice + rand.Intn(11) - 5
		tradeQty := rand.Intn(10) + 1
		tradeSide := []string{"buy", "sell"}[rand.Intn(2)]
		
		tradeMsg := models.Message{
			Type: "trade",
			Trade: &models.Trade{
				Price:     tradePrice,
				Quantity:  tradeQty,
				Side:      tradeSide,
				Timestamp: time.Now().UnixMilli(),
			},
		}

		freq++
		totalQty += tradeQty
		tradeValue := float64(tradePrice) * float64(tradeQty) / 1000.0
		totalVal += tradeValue

		if tradeSide == "buy" {
			totalBuy += tradeValue
		} else {
			totalSell += tradeValue
		}

		if tradePrice > high {
			high = tradePrice
		}
		if tradePrice < low {
			low = tradePrice
		}

		chg := tradePrice - prev
		percent := float64(chg) / float64(prev) * 100

		avg := float64(totalVal) * 1000.0 / float64(totalQty)

		summaryMsg := models.Message{
			Type: "summary",
			Summary: &models.Summary{
				Prev:    prev,
				Open:    open,
				Lot:     totalQty,
				Chg:     chg,
				High:    high,
				Val:     utils.RoundFloat(totalVal, 1),
				Percent: utils.RoundFloat(percent, 2),
				Low:     low,
				Avg:     utils.RoundFloat(avg, 2),
				Freq:    freq,
				FBuy:    utils.RoundFloat(totalBuy, 1),
				FSell:   utils.RoundFloat(totalSell, 1),
			},
		}

		if err := conn.WriteJSON(orderbookMsg); err != nil {
			log.Println("Write error:", err)
			break
		}

		if err := conn.WriteJSON(tradeMsg); err != nil {
			log.Println("Write error:", err)
			break
		}

		if err := conn.WriteJSON(summaryMsg); err != nil {
			log.Println("Write error:", err)
			break
		}

		basePrice += rand.Intn(3) - 1

		time.Sleep(300 * time.Millisecond)
	}
}
