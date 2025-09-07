package traiding.actors

import akka.actor.typed.Behavior
import akka.actor.typed.scaladsl.Behaviors
import traiding.model.Protocols.RiskCommand

object RiskEvaluatorActor {

  def apply(): Behavior[RiskCommand] = Behaviors.setup { ctx =>
    Behaviors.receiveMessage {
      case RiskCommand.EvaluateTrade(trade) =>
        ctx.log.info(s"Evaluating risk for trade ${trade.id}")
        // risk logic here
        Behaviors.same
    }
  }
}