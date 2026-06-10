package dev.iv4n89.formacion.streams;

import java.util.*;
import java.util.function.*;
import java.util.stream.Collector;

/**
 * Collectors y Gatherers propios. Los Gatherers (JEP 485) son estándar desde Java 24;
 * aquí se implementan los equivalentes como Collector para Java 21.
 */
public final class ColectoresPropios {

    private ColectoresPropios() {}

    /** Top-N elementos según un comparador, en O(n log k) con un heap acotado. */
    public static <T> Collector<T, ?, List<T>> topN(int n, Comparator<? super T> comparador) {
        return Collector.of(
                () -> new PriorityQueue<T>(comparador),
                (heap, elem) -> {
                    heap.offer(elem);
                    if (heap.size() > n) heap.poll();
                },
                (a, b) -> {
                    b.forEach(elem -> {
                        a.offer(elem);
                        if (a.size() > n) a.poll();
                    });
                    return a;
                },
                heap -> {
                    List<T> lista = new ArrayList<>(heap);
                    lista.sort(comparador.reversed());
                    return lista;
                });
    }

    /** Estadísticas en una sola pasada: media y desviación típica (algoritmo de Welford). */
    public record Estadisticas(long n, double media, double desviacion) {}

    public static <T> Collector<T, ?, Estadisticas> estadisticas(ToDoubleFunction<? super T> extractor) {
        final class Acc {
            long n;
            double media;
            double m2;

            void add(double x) {
                n++;
                double delta = x - media;
                media += delta / n;
                m2 += delta * (x - media);
            }

            Acc merge(Acc o) {
                if (o.n == 0) return this;
                if (n == 0) return o;
                long total = n + o.n;
                double delta = o.media - media;
                double nuevaMedia = media + delta * o.n / total;
                m2 = m2 + o.m2 + delta * delta * n * o.n / total;
                media = nuevaMedia;
                n = total;
                return this;
            }
        }
        return Collector.of(
                Acc::new,
                (acc, t) -> acc.add(extractor.applyAsDouble(t)),
                Acc::merge,
                acc -> new Estadisticas(acc.n, acc.media, acc.n > 1 ? Math.sqrt(acc.m2 / (acc.n - 1)) : 0));
    }

    /** Agrupa elementos consecutivos en ventanas de tamaño fijo. */
    public static <T> Collector<T, ?, List<List<T>>> ventanas(int tamano) {
        return Collector.<T, List<List<T>>, List<List<T>>>of(
                ArrayList::new,
                (ventanas, elem) -> {
                    if (ventanas.isEmpty() || ventanas.getLast().size() == tamano) {
                        ventanas.add(new ArrayList<>(tamano));
                    }
                    ventanas.getLast().add(elem);
                },
                (a, b) -> { throw new UnsupportedOperationException("ventanas() no soporta streams paralelos"); },
                Collections::unmodifiableList);
    }
}
