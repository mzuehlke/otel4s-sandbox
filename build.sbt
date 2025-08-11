ThisBuild / scalaVersion := "3.7.2"

val openTelemetryVersion = "1.53.0"
val otel4sVersion        = "0.13.1"
val otel4sAgentVersion   = "0.0.2"

val dependencies = Seq(
  "io.opentelemetry" % "opentelemetry-exporter-logging"            % openTelemetryVersion,
  "io.opentelemetry" % "opentelemetry-sdk-extension-autoconfigure" % openTelemetryVersion,
  "org.typelevel"   %% "otel4s-oteljava"                           % otel4sVersion,
  "org.typelevel"   %% "otel4s-oteljava-context-storage"           % otel4sVersion
)
val openTelemetryAgent = "io.github.irevive" % "otel4s-opentelemetry-javaagent" % otel4sAgentVersion % Runtime

val jvmOptions = Seq(
  "-Dotel.traces.exporter=logging",
  "-Dotel.metrics.exporter=none",
  "-Dotel.logs.exporter=logging",
  "-Dcats.effect.trackFiberContext=true"
)

val agent = project
  .in(file("agent"))
  .enablePlugins(JavaAgent)
  .settings(
    libraryDependencies ++= dependencies,
    javaAgents += openTelemetryAgent,
    fork := true,
    javaOptions ++= jvmOptions
  )

val manual = project
  .in(file("manual"))
  .settings(
    libraryDependencies ++= dependencies,
    fork := true,
    javaOptions ++= jvmOptions,
    javaOptions += "-Dotel.java.global-autoconfigure.enabled=true"
  )
