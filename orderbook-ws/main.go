package main

import (
	"orderbook-ws/handlers"

	"github.com/gin-gonic/gin"
)

func main() {
	r := gin.Default()
	r.GET("/ws", handlers.WsHandler)

	r.Run(":8080")
}
