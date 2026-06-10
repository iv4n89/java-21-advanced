package dev.iv4n89.formacion.streams;

import dev.iv4n89.formacion.streams.AnalisisPedidos.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class StreamsTest {

    private static Linea linea(String prod, String cat, int uds, String precio) {
        return new Linea(prod, cat, uds, new BigDecimal(precio));
    }

    private final List<Pedido> pedidos = List.of(
            new Pedido("1", "ana", LocalDate.of(2026, 6, 3), List.of(
                    linea("teclado", "perifericos", 1, "80.00"), linea("raton", "perifericos", 2, "25.00"))),
            new Pedido("2", "luis", LocalDate.of(2026, 6, 20), List.of(
                    linea("monitor", "pantallas", 1, "300.00"))),
            new Pedido("3", "ana", LocalDate.of(2026, 7, 1), List.of(
                    linea("raton", "perifericos", 1, "25.00"))),
            new Pedido("4", "eva", LocalDate.of(2026, 7, 15), List.of(
                    linea("cable", "accesorios", 10, "5.00"))));

    @Test
    void facturacionMensual() {
        var f = AnalisisPedidos.facturacionMensual(pedidos);
        assertEquals(new BigDecimal("430.00"), f.get(YearMonth.of(2026, 6)));
        assertEquals(new BigDecimal("75.00"), f.get(YearMonth.of(2026, 7)));
    }

    @Test
    void unidadesYFavoritos() {
        assertEquals(Map.of("accesorios", 10, "pantallas", 1, "perifericos", 4),
                AnalisisPedidos.unidadesPorCategoria(pedidos));
        assertEquals("raton", AnalisisPedidos.productoFavoritoPorCliente(pedidos).get("ana"));
    }

    @Test
    void mejoresClientes() {
        assertEquals(List.of("luis", "ana"), AnalisisPedidos.mejoresClientes(pedidos, 2));
    }

    @Test
    void estadisticasEnParaleloCoincidenConSecuencial() {
        List<Integer> datos = IntStream.rangeClosed(1, 10_000).boxed().toList();
        var seq = datos.stream().collect(ColectoresPropios.estadisticas(Integer::doubleValue));
        var par = datos.parallelStream().collect(ColectoresPropios.estadisticas(Integer::doubleValue));
        assertEquals(5000.5, seq.media(), 1e-9);
        assertEquals(seq.media(), par.media(), 1e-9);
        assertEquals(seq.desviacion(), par.desviacion(), 1e-6);
    }

    @Test
    void ventanas() {
        var v = IntStream.range(0, 7).boxed().collect(ColectoresPropios.ventanas(3));
        assertEquals(List.of(List.of(0, 1, 2), List.of(3, 4, 5), List.of(6)), v);
    }
}
