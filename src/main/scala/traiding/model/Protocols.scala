package traiding.model

// Combine all message protocols for clarity
object Protocols {

  // Commands sent to the routing actor
  sealed trait TradeRouterCommand
  object TradeRouterCommand {
    final case class NewTrade(trade: Trade) extends TradeRouterCommand
  }

  // Messages for pricing
  sealed trait PricingCommand
  object PricingCommand {
    final case class PriceTrade(trade: Trade) extends PricingCommand
  }

  // Messages for risk evaluation
  sealed trait RiskCommand
  object RiskCommand {
    final case class EvaluateTrade(trade: Trade) extends RiskCommand
  }
}


