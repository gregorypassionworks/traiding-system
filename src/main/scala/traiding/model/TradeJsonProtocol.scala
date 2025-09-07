package traiding.model

import spray.json._

import java.time.Instant

object TradeJsonProtocol extends DefaultJsonProtocol {

  // 1. Add this Instant formatter
  implicit object InstantJsonFormat extends JsonFormat[Instant] {
    def write(i: Instant): JsValue = JsString(i.toString)
    def read(value: JsValue): Instant = value match {
      case JsString(str) =>
        try Instant.parse(str)
        catch {
          case e: Exception =>
            throw DeserializationException(s"Invalid timestamp: $str", e)
        }
      case other =>
        throw DeserializationException(s"Expected ISO-8601 string for Instant, got: $other")
    }
  }

  // 2. Now your Trade format can see the InstantJsonFormat
  implicit val tradeFormat: RootJsonFormat[Trade] =
    jsonFormat5(Trade)   // adjust if your Trade has a different arity
}

