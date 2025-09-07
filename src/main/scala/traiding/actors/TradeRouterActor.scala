package traiding.actors

import akka.actor.typed.scaladsl.Behaviors
import akka.actor.typed.{ActorRef, Behavior}
import traiding.model.Protocols._

object TradeRouterActor {

  def apply(
    pricingRef: ActorRef[PricingCommand],
    riskRef:    ActorRef[RiskCommand]
  ): Behavior[TradeRouterCommand] = Behaviors.setup { _ =>
    Behaviors.receiveMessage {
      case TradeRouterCommand.NewTrade(trade) =>
        pricingRef ! PricingCommand.PriceTrade(trade)
        riskRef    ! RiskCommand.EvaluateTrade(trade)
        Behaviors.same
    }
  }
}

