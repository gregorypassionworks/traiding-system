package traiding.model

import java.time.Instant

final case class Trade(
  id:        String,
  symbol:    String,
  quantity:  BigDecimal,
  price:     BigDecimal,
  timestamp: Instant
)


