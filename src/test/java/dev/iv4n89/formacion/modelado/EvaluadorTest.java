package dev.iv4n89.formacion.modelado;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static dev.iv4n89.formacion.modelado.Expr.*;
import static org.junit.jupiter.api.Assertions.*;

class EvaluadorTest {

    @Test
    void evaluaExpresionConVariables() {
        Expr e = add(mul(num(2), var("x")), num(3));
        assertEquals(13.0, Evaluador.evaluar(e, Map.of("x", 5.0)));
    }

    @Test
    void lanzaErrorConVariableNoDefinida() {
        assertThrows(IllegalArgumentException.class, () -> Evaluador.evaluar(var("y"), Map.of()));
    }

    @Test
    void lanzaErrorAlDividirPorCero() {
        assertThrows(ArithmeticException.class, () -> Evaluador.evaluar(div(num(1), num(0)), Map.of()));
    }

    @Test
    void simplificaNeutrosYConstantes() {
        Expr e = add(mul(num(1), var("x")), mul(num(0), var("y")));
        assertEquals(var("x"), Evaluador.simplificar(e));
        assertEquals(num(7), Evaluador.simplificar(add(num(3), num(4))));
        assertEquals(var("z"), Evaluador.simplificar(neg(neg(var("z")))));
    }

    @Test
    void muestraExpresion() {
        assertEquals("(2 * x + 3)", Evaluador.mostrar(add(mul(num(2), var("x")), num(3))));
    }

    @Test
    void resultadoEncadenaOperaciones() {
        Resultado<Integer, String> r = Resultado.<String, String>ok("42")
                .map(Integer::parseInt)
                .flatMap(n -> n > 0 ? Resultado.ok(n * 2) : Resultado.err("negativo"));
        assertEquals(84, r.orElse(-1));

        Resultado<Integer, String> fallo = Resultado.<Integer, String>err("boom").map(n -> n + 1);
        assertEquals(-1, fallo.orElse(-1));
    }
}
