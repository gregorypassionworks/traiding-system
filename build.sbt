version := "0.1.0-SNAPSHOT"

scalaVersion := "2.13.12"

lazy val root = (project in file("."))
  .settings(
    name := "TradingSystem"
  )

val akkaHttpVersion= "10.2.10"
val zHttpVersion = "2.0.0-RC10"
val zioVersion = "2.0.0"
lazy val akkaVersion       = "2.6.20"

libraryDependencies ++= Seq(
  "org.scalatest" %% "scalatest" % "3.2.19" % Test,

  "com.typesafe.scala-logging" %% "scala-logging" % "3.9.5",
  "org.slf4j" % "slf4j-api" % "2.0.17",
  "ch.qos.logback" % "logback-classic" % "1.5.18",

  "com.typesafe.akka"     %% "akka-actor-typed"      % akkaVersion,
  "com.typesafe.akka"     %% "akka-stream"           % akkaVersion,

  // Akka HTTP
  "com.typesafe.akka"     %% "akka-http"             % akkaHttpVersion,
  "com.typesafe.akka"     %% "akka-http-spray-json"  % akkaHttpVersion, // JSON support

  "dev.zio" %% "zio" % "2.0.13",
  "dev.zio" %% "zio-json" % "0.5.0",
  "io.d11" %% "zhttp" % "2.0.0-RC10",
)

libraryDependencies ++= Seq(
  "com.typesafe.akka"     %% "akka-actor-testkit-typed"  % akkaVersion % Test,
  "com.typesafe.akka"     %% "akka-http-testkit"      % akkaHttpVersion % Test,
  "dev.zio"               %% "zio-test"                  % zioVersion  % Test,
  "dev.zio"               %% "zio-test-sbt"              % zioVersion  % Test
)