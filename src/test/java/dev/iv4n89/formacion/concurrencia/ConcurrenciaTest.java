package dev.iv4n89.formacion.concurrencia;

import dev.iv4n89.formacion.concurrencia.DescargadorConcurrente.Resultado;
import org.junit.jupiter.api.Test;

import java.time.*;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class ConcurrenciaTest {

    @Test
    void ejecutaMilesDeTareasRespetandoElLimite() throws InterruptedException {
        var activas = new AtomicInteger();
        var maxObservado = new AtomicInteger();
        List<Integer> entradas = IntStream.range(0, 2_000).boxed().toList();

        try (var d = new DescargadorConcurrente<Integer, Integer>(50, Duration.ofSeconds(10))) {
            var resultados = d.ejecutar(entradas, n -> {
                int actual = activas.incrementAndGet();
                maxObservado.accumulateAndGet(actual, Math::max);
                try { Thread.sleep(5); } catch (InterruptedException e) { throw new RuntimeException(e); }
                activas.decrementAndGet();
                return n * 2;
            });

            assertEquals(2_000, resultados.size());
            assertTrue(resultados.stream().allMatch(r -> r instanceof Resultado.Exito));
            assertTrue(maxObservado.get() <= 50, "máx concurrencia: " + maxObservado.get());
        }
    }

    @Test
    void capturaFallosYTimeouts() throws InterruptedException {
        try (var d = new DescargadorConcurrente<Integer, String>(10, Duration.ofMillis(200))) {
            var resultados = d.ejecutar(List.of(1, 2, 3), n -> switch (n) {
                case 1 -> "ok";
                case 2 -> throw new IllegalStateException("fallo");
                default -> {
                    try { Thread.sleep(2_000); } catch (InterruptedException e) { throw new RuntimeException(e); }
                    yield "tarde";
                }
            });
            assertInstanceOf(Resultado.Exito.class, resultados.get(0));
            assertInstanceOf(Resultado.Fallo.class, resultados.get(1));
            assertInstanceOf(Resultado.Fallo.class, resultados.get(2));
        }
    }

    @Test
    void circuitBreakerSeAbreYSeRecupera() {
        var reloj = new RelojMutable(Instant.parse("2026-01-01T00:00:00Z"));
        var cb = new CircuitBreaker(2, Duration.ofSeconds(30), reloj);

        for (int i = 0; i < 2; i++) {
            assertThrows(RuntimeException.class, () -> cb.ejecutar(() -> { throw new RuntimeException("x"); }));
        }
        assertEquals(CircuitBreaker.Estado.ABIERTO, cb.estado());
        assertThrows(CircuitBreaker.CircuitoAbiertoException.class, () -> cb.ejecutar(() -> "no llega"));

        reloj.avanzar(Duration.ofSeconds(31));
        assertEquals("ok", cb.ejecutar(() -> "ok"));
        assertEquals(CircuitBreaker.Estado.CERRADO, cb.estado());
    }

    private static final class RelojMutable extends Clock {
        private Instant ahora;
        RelojMutable(Instant inicio) { this.ahora = inicio; }
        void avanzar(Duration d) { ahora = ahora.plus(d); }
        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zone) { return this; }
        @Override public Instant instant() { return ahora; }
    }
}
