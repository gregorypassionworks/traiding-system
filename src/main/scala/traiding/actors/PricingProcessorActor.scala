package traiding.actors

import akka.actor.typed.Behavior
import akka.actor.typed.scaladsl.Behaviors
import traiding.model.Protocols.PricingCommand

object PricingProcessorActor {

  def apply(): Behavior[PricingCommand] = Behaviors.setup { ctx =>
    Behaviors.receiveMessage {
      case PricingCommand.PriceTrade(trade) =>
        ctx.log.info(s"Pricing trade ${trade.id}")
        // pricing logic here
        Behaviors.same
    }
  }
}