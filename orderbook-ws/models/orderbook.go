package models

type Order struct {
	Price    int `json:"price"`
	Quantity int `json:"quantity"`
}

type Trade struct {
	Price     int    `json:"price"`
	Quantity  int    `json:"quantity"`
	Side      string `json:"side"`
	Timestamp int64  `json:"timestamp"`
}

type Summary struct {
	Prev     int     `json:"prev"`
	Open     int     `json:"open"`
	Lot      int     `json:"lot"`
	Chg      int     `json:"chg"`
	High     int     `json:"high"`
	Val      float64 `json:"val"`
	Percent  float64 `json:"percent"`
	Low      int     `json:"low"`
	Avg      float64 `json:"avg"`
	Freq     int     `json:"freq"`
	FBuy     float64 `json:"f_buy"`
	FSell    float64 `json:"f_sell"`
}

type Message struct {
	Type    string   `json:"type"`
	Bids    []Order  `json:"bids,omitempty"`
	Asks    []Order  `json:"asks,omitempty"`
	Trade   *Trade   `json:"trade,omitempty"`
	Summary *Summary `json:"summary,omitempty"`
}
