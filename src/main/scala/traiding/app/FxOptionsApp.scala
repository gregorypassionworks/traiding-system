package traiding.app

import akka.actor.typed.{ActorRef, ActorSystem, SpawnProtocol}
import akka.http.scaladsl.Http
import akka.http.scaladsl.marshallers.sprayjson.SprayJsonSupport._
import akka.http.scaladsl.server.Directives._
import akka.http.scaladsl.server.Route
import traiding.actors.{PricingProcessorActor, RiskEvaluatorActor, TradeRouterActor}
import traiding.model.Protocols.{PricingCommand, RiskCommand, TradeRouterCommand}
import traiding.model.Trade
import traiding.model.TradeJsonProtocol._
import zio._

object FxOptionsApp extends ZIOAppDefault {

  // Layer providing an ActorSystem
  private val actorSystemLayer: ULayer[ActorSystem[SpawnProtocol.Command]] =
    ZLayer.scoped {
      ZIO.acquireRelease(
        ZIO.attempt(ActorSystem(SpawnProtocol(), "FXOptionsSystem")).orDie
      )(sys =>
        ZIO.attempt(sys.terminate()).orDie
      )
    }

  // Main program
  override def run: ZIO[Any, Throwable, Unit] = {
    (for {
      // 1. get the ActorSystem
      system <- ZIO.service[ActorSystem[SpawnProtocol.Command]]

      // 2. spawn pricing & risk actors in parallel
      refs <- ZIO.collectAllPar(List(
        ZIO.attempt(system.systemActorOf(PricingProcessorActor(), "pricing-actor")),
        ZIO.attempt(system.systemActorOf(RiskEvaluatorActor(),   "risk-actor"))
      ))
      pricingRef       = refs.head.asInstanceOf[ActorRef[PricingCommand]]
      riskRef          = refs(1).asInstanceOf[ActorRef[RiskCommand]]

      // 3. spawn the router actor
      routerRef <- ZIO.attempt(
        system.systemActorOf(
          TradeRouterActor(pricingRef, riskRef),
          "trade-router"
        )
      )

      // 4. define the HTTP route
      tradesRoute: Route =
        path("trades") {
          post {
            entity(as[Trade]) { trade =>
              complete {
                routerRef ! TradeRouterCommand.NewTrade(trade)
                "accepted"
              }
            }
          }
        }

      // 5. start Akka HTTP server
      _ <- ZIO.fromFuture { implicit _ =>
        Http()(system.classicSystem)
          .newServerAt("0.0.0.0", 8080)
          .bind(Route.toFunction(tradesRoute)(system.classicSystem))
      }

      _ <- ZIO.logInfo("Server online at http://localhost:8080/")
      _ <- ZIO.never
    } yield ())
      .provide(actorSystemLayer)
  }
}
