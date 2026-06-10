package dev.iv4n89.formacion.streams;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.*;

/** Ejercicios de agregación con streams sobre un dominio de pedidos. */
public final class AnalisisPedidos {

    public record Linea(String producto, String categoria, int unidades, BigDecimal precioUnitario) {
        public BigDecimal total() { return precioUnitario.multiply(BigDecimal.valueOf(unidades)); }
    }

    public record Pedido(String id, String cliente, LocalDate fecha, List<Linea> lineas) {
        public BigDecimal total() {
            return lineas.stream().map(Linea::total).reduce(BigDecimal.ZERO, BigDecimal::add);
        }
    }

    private AnalisisPedidos() {}

    public static Map<YearMonth, BigDecimal> facturacionMensual(List<Pedido> pedidos) {
        return pedidos.stream().collect(groupingBy(
                p -> YearMonth.from(p.fecha()),
                TreeMap::new,
                reducing(BigDecimal.ZERO, Pedido::total, BigDecimal::add)));
    }

    public static Map<String, Integer> unidadesPorCategoria(List<Pedido> pedidos) {
        return pedidos.stream()
                .flatMap(p -> p.lineas().stream())
                .collect(groupingBy(Linea::categoria, TreeMap::new, summingInt(Linea::unidades)));
    }

    /** Para cada cliente, el producto que más ha comprado (por unidades). */
    public static Map<String, String> productoFavoritoPorCliente(List<Pedido> pedidos) {
        return pedidos.stream().collect(groupingBy(
                Pedido::cliente,
                TreeMap::new,
                collectingAndThen(
                        flatMapping(p -> p.lineas().stream(), groupingBy(Linea::producto, summingInt(Linea::unidades))),
                        porProducto -> porProducto.entrySet().stream()
                                .max(Map.Entry.<String, Integer>comparingByValue()
                                        .thenComparing(Map.Entry.comparingByKey(Comparator.reverseOrder())))
                                .map(Map.Entry::getKey)
                                .orElseThrow())));
    }

    public static List<String> mejoresClientes(List<Pedido> pedidos, int n) {
        record Gasto(String cliente, BigDecimal total) {}
        return pedidos.stream()
                .collect(groupingBy(Pedido::cliente, reducing(BigDecimal.ZERO, Pedido::total, BigDecimal::add)))
                .entrySet().stream()
                .map(e -> new Gasto(e.getKey(), e.getValue()))
                .collect(ColectoresPropios.topN(n, Comparator.comparing(Gasto::total)))
                .stream()
                .map(Gasto::cliente)
                .collect(Collectors.toList());
    }
}
