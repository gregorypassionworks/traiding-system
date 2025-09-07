package traiding.app

import akka.actor.testkit.typed.scaladsl.ActorTestKit
import akka.actor.typed.ActorRef
import akka.http.scaladsl.marshallers.sprayjson.SprayJsonSupport._
import akka.http.scaladsl.model.StatusCodes
import akka.http.scaladsl.server.Directives._
import akka.http.scaladsl.server.Route
import akka.http.scaladsl.testkit.ScalatestRouteTest
import org.scalatest.BeforeAndAfterAll
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import traiding.actors.TradeRouterActor
import traiding.model.Protocols._
import traiding.model.Trade
import traiding.model.TradeJsonProtocol._
import java.time.Instant

class FxOptionsAppSpec
  extends AnyWordSpec
    with Matchers
    with ScalatestRouteTest
    with BeforeAndAfterAll {

  // create a single ActorTestKit
  private lazy val testKit = ActorTestKit()

  // tell ScalatestRouteTest to use our classicSystem
  override def createActorSystem(): akka.actor.ActorSystem =
    testKit.system.classicSystem

  // shut down ActorTestKit when done
  override protected def afterAll(): Unit = {
    testKit.shutdownTestKit()
    super.afterAll()
  }

  // now we can spawn probes and the router under test
  private val pricingProbe = testKit.createTestProbe[PricingCommand]()
  private val riskProbe    = testKit.createTestProbe[RiskCommand]()

  private val routerRef: ActorRef[TradeRouterCommand] =
    testKit.spawn(
      TradeRouterActor(pricingProbe.ref, riskProbe.ref),
      "test-trade-router"
    )

  // the same route as in your app
  private val route: Route =
    path("trades") {
      post {
        entity(as[Trade]) { trade =>
          routerRef ! TradeRouterCommand.NewTrade(trade)
          complete("accepted")
        }
      }
    }

  "POST /trades" should {
    "return 200 OK and forward NewTrade to pricing & risk actors" in {
      val now   = Instant.parse("2025-09-07T12:00:00Z")
      val trade = Trade("T-1", "EURUSD", BigDecimal(100), BigDecimal("1.2345"), now)

      // Spray-JSON + ScalaTestRouteTest will marshal 'trade' for you
      Post("/trades", trade) ~> route ~> check {
        status shouldBe StatusCodes.OK
        responseAs[String] shouldBe "accepted"
      }

      pricingProbe.expectMessage(PricingCommand.PriceTrade(trade))
      riskProbe.expectMessage(RiskCommand.EvaluateTrade(trade))
    }
  }
}
