package dev.iv4n89.formacion.modelado;

import dev.iv4n89.formacion.modelado.Expr.*;

import java.util.Map;

/**
 * Operaciones sobre {@link Expr} usando pattern matching en switch (Java 21),
 * record patterns anidados y guardas con {@code when}.
 */
public final class Evaluador {

    private Evaluador() {}

    public static double evaluar(Expr expr, Map<String, Double> entorno) {
        return switch (expr) {
            case Num(var v) -> v;
            case Var(var nombre) -> {
                Double valor = entorno.get(nombre);
                if (valor == null) throw new IllegalArgumentException("Variable no definida: " + nombre);
                yield valor;
            }
            case Neg(var e) -> -evaluar(e, entorno);
            case Add(var l, var r) -> evaluar(l, entorno) + evaluar(r, entorno);
            case Mul(var l, var r) -> evaluar(l, entorno) * evaluar(r, entorno);
            case Div(var l, var r) -> {
                double divisor = evaluar(r, entorno);
                if (divisor == 0) throw new ArithmeticException("División por cero");
                yield evaluar(l, entorno) / divisor;
            }
        };
    }

    /** Simplificación algebraica de un paso, aplicada recursivamente. */
    public static Expr simplificar(Expr expr) {
        return switch (expr) {
            case Add(var l, var r) -> simplificarSuma(simplificar(l), simplificar(r));
            case Mul(var l, var r) -> simplificarProducto(simplificar(l), simplificar(r));
            case Div(var l, var r) -> {
                Expr sl = simplificar(l), sr = simplificar(r);
                yield (sr instanceof Num(var d) && d == 1) ? sl : new Div(sl, sr);
            }
            case Neg(Neg(var inner)) -> simplificar(inner);
            case Neg(Num(var v)) -> new Num(-v);
            case Neg(var e) -> new Neg(simplificar(e));
            case Num n -> n;
            case Var v -> v;
        };
    }

    private static Expr simplificarSuma(Expr l, Expr r) {
        return switch (new Add(l, r)) {
            case Add(Num(var a), Num(var b)) -> new Num(a + b);
            case Add(Num(var z), var e) when z == 0 -> e;
            case Add(var e, Num(var z)) when z == 0 -> e;
            case Add a -> a;
        };
    }

    private static Expr simplificarProducto(Expr l, Expr r) {
        return switch (new Mul(l, r)) {
            case Mul(Num(var a), Num(var b)) -> new Num(a * b);
            case Mul(Num(var z), var ignored) when z == 0 -> new Num(0);
            case Mul(var ignored, Num(var z)) when z == 0 -> new Num(0);
            case Mul(Num(var u), var e) when u == 1 -> e;
            case Mul(var e, Num(var u)) when u == 1 -> e;
            case Mul m -> m;
        };
    }

    public static String mostrar(Expr expr) {
        return switch (expr) {
            case Num(var v) when v == Math.floor(v) && !Double.isInfinite(v) -> String.valueOf((long) v);
            case Num(var v) -> String.valueOf(v);
            case Var(var n) -> n;
            case Neg(var e) -> "-" + mostrar(e);
            case Add(var l, var r) -> "(" + mostrar(l) + " + " + mostrar(r) + ")";
            case Mul(var l, var r) -> mostrar(l) + " * " + mostrar(r);
            case Div(var l, var r) -> mostrar(l) + " / " + mostrar(r);
        };
    }
}
