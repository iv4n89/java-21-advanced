package dev.iv4n89.formacion.concurrencia;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.function.Function;

/**
 * Ejecuta muchas tareas bloqueantes (I/O simulada) con virtual threads,
 * limitando la concurrencia con un {@link Semaphore} y aplicando timeout por tarea.
 */
public final class DescargadorConcurrente<I, O> implements AutoCloseable {

    public sealed interface Resultado<I, O> {
        I entrada();
        record Exito<I, O>(I entrada, O valor) implements Resultado<I, O> {}
        record Fallo<I, O>(I entrada, Throwable causa) implements Resultado<I, O> {}
    }

    private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
    private final Semaphore permisos;
    private final Duration timeout;

    public DescargadorConcurrente(int maxConcurrencia, Duration timeout) {
        this.permisos = new Semaphore(maxConcurrencia);
        this.timeout = timeout;
    }

    public List<Resultado<I, O>> ejecutar(List<I> entradas, Function<I, O> tarea) throws InterruptedException {
        List<Future<O>> futuros = new ArrayList<>(entradas.size());
        for (I entrada : entradas) {
            futuros.add(executor.submit(() -> {
                permisos.acquire();
                try {
                    return tarea.apply(entrada);
                } finally {
                    permisos.release();
                }
            }));
        }

        List<Resultado<I, O>> resultados = new ArrayList<>(entradas.size());
        for (int i = 0; i < entradas.size(); i++) {
            I entrada = entradas.get(i);
            Future<O> futuro = futuros.get(i);
            try {
                resultados.add(new Resultado.Exito<>(entrada, futuro.get(timeout.toMillis(), TimeUnit.MILLISECONDS)));
            } catch (ExecutionException e) {
                resultados.add(new Resultado.Fallo<>(entrada, e.getCause()));
            } catch (TimeoutException e) {
                futuro.cancel(true);
                resultados.add(new Resultado.Fallo<>(entrada, e));
            }
        }
        return resultados;
    }

    @Override
    public void close() {
        executor.close();
    }
}
