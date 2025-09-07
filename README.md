# traiding-system

A lightweight FX trading system built with Scala, Akka Typed Actors, ZIO, and Akka HTTP.  
It exposes a single HTTP endpoint for submitting trades, routes them through pricing and risk actors, and demonstrates a ZIO-powered application lifecycle.

---

## Features

- Typed actor pipeline with Akka Typed
- JSON marshalling via Spray JSON
- ZIO application bootstrap and graceful shutdown
- HTTP POST endpoint at `/trades`
- Modular actors:
    - `PricingActor` adjusts pricing
    - `RiskActor` evaluates trade risk
    - `TradeRouterActor` orchestrates and forwards

---

## Prerequisites

- Java 17 or newer
- sbt 1.8+
- Git

---

## Getting Started

1. Clone the repository  
   Replace `<owner>` with the GitHub account or organization name hosting this repo (the part before `/traiding-system` in the URL):
   ```bash
   git clone https://github.com/<owner>/traiding-system.git

## HTTP API

### Submit a Trade

- **Endpoint:**  
  `POST /trades`
- **Content-Type:**  
  `application/json`
- **Request Body Example:**
  ```json
  {
    "id":        "T-1001",
    "symbol":    "EUR/USD",
    "quantity":  250000,
    "price":     1.2345,
    "timestamp": "2025-09-07T12:00:00Z"
  }

### cURL Example
```text
curl -v \
  -X POST http://localhost:8080/trades \
  -H "Content-Type: application/json" \
  -d '{
    "id": "T-1001",
    "symbol": "EUR/USD",
    "quantity": 250000,
    "price": 1.2345,
    "timestamp": "2025-09-07T12:00:00Z"
  }'

Success Response

HTTP/1.1 200 OK
accepted