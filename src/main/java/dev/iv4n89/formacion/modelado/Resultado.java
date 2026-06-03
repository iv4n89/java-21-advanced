package dev.iv4n89.formacion.modelado;

import java.util.function.Function;

/**
 * Tipo Result al estilo de Rust/FP: alternativa explícita a las excepciones
 * para errores de dominio esperables.
 */
public sealed interface Resultado<T, E> {

    record Ok<T, E>(T valor) implements Resultado<T, E> {}

    record Err<T, E>(E error) implements Resultado<T, E> {}

    static <T, E> Resultado<T, E> ok(T valor) { return new Ok<>(valor); }

    static <T, E> Resultado<T, E> err(E error) { return new Err<>(error); }

    default <U> Resultado<U, E> map(Function<? super T, ? extends U> f) {
        return switch (this) {
            case Ok<T, E>(var v) -> new Ok<>(f.apply(v));
            case Err<T, E>(var e) -> new Err<>(e);
        };
    }

    default <U> Resultado<U, E> flatMap(Function<? super T, Resultado<U, E>> f) {
        return switch (this) {
            case Ok<T, E>(var v) -> f.apply(v);
            case Err<T, E>(var e) -> new Err<>(e);
        };
    }

    default T orElse(T alternativa) {
        return switch (this) {
            case Ok<T, E>(var v) -> v;
            case Err<T, E> ignored -> alternativa;
        };
    }
}
