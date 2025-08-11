import cats.effect.IOApp
import cats.effect.*
import org.typelevel.otel4s.Attribute
import org.typelevel.otel4s.context.LocalProvider
import org.typelevel.otel4s.oteljava.OtelJava
import org.typelevel.otel4s.oteljava.context.{Context, IOLocalContextStorage}
import org.typelevel.otel4s.trace.{Span, SpanOps, Tracer}

import scala.concurrent.duration.*

object Main extends IOApp.Simple:
  def run: IO[Unit] =
    given LocalProvider[IO, Context] = IOLocalContextStorage.localProvider[IO]
    OtelJava
      .autoConfigured[IO]()
      .use: otelJava =>
        for
          given Tracer[IO] <- otelJava.tracerProvider.get("sandbox-manual")
          result           <- program()
          _                <- IO.sleep(2.seconds)
        yield result

  def program()(using tracer: Tracer[IO]): IO[Unit] =
    tracer
      .span("main-span", Attribute("atrt", ""))
      .use: span =>
        for
          currentSpanContext <- tracer.currentSpanContext
          _                  <- IO.println(s"LOG: span ${span.context}")
          _                  <- IO.println(s"LOG: tracer.currentSpanContext $currentSpanContext")
        yield ()
