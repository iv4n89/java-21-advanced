package dev.iv4n89.formacion.modelado;

/**
 * Árbol de expresiones aritméticas modelado como tipo algebraico (sealed + records).
 * El compilador conoce todos los subtipos, así que los switch sobre Expr son exhaustivos
 * sin necesidad de rama default.
 */
public sealed interface Expr {

    record Num(double value) implements Expr {}

    record Var(String name) implements Expr {}

    record Neg(Expr expr) implements Expr {}

    record Add(Expr left, Expr right) implements Expr {}

    record Mul(Expr left, Expr right) implements Expr {}

    record Div(Expr left, Expr right) implements Expr {}

    static Expr num(double v) { return new Num(v); }
    static Expr var(String n) { return new Var(n); }
    static Expr add(Expr l, Expr r) { return new Add(l, r); }
    static Expr mul(Expr l, Expr r) { return new Mul(l, r); }
    static Expr div(Expr l, Expr r) { return new Div(l, r); }
    static Expr neg(Expr e) { return new Neg(e); }
}
