package dev.iv4n89.formacion.concurrencia;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

/**
 * Circuit breaker thread-safe con tres estados: CERRADO, ABIERTO y SEMI_ABIERTO.
 * Usa ReentrantLock en lugar de synchronized para no "anclar" virtual threads.
 */
public final class CircuitBreaker {

    public enum Estado { CERRADO, ABIERTO, SEMI_ABIERTO }

    public static final class CircuitoAbiertoException extends RuntimeException {
        public CircuitoAbiertoException() { super("Circuito abierto"); }
    }

    private final int umbralFallos;
    private final Duration tiempoApertura;
    private final Clock reloj;
    private final ReentrantLock lock = new ReentrantLock();

    private Estado estado = Estado.CERRADO;
    private int fallosConsecutivos = 0;
    private Instant abiertoDesde = Instant.MIN;

    public CircuitBreaker(int umbralFallos, Duration tiempoApertura, Clock reloj) {
        this.umbralFallos = umbralFallos;
        this.tiempoApertura = tiempoApertura;
        this.reloj = reloj;
    }

    public <T> T ejecutar(Supplier<T> accion) {
        lock.lock();
        try {
            if (estado == Estado.ABIERTO) {
                if (reloj.instant().isBefore(abiertoDesde.plus(tiempoApertura))) {
                    throw new CircuitoAbiertoException();
                }
                estado = Estado.SEMI_ABIERTO;
            }
        } finally {
            lock.unlock();
        }

        try {
            T resultado = accion.get();
            registrarExito();
            return resultado;
        } catch (RuntimeException e) {
            registrarFallo();
            throw e;
        }
    }

    public Estado estado() {
        lock.lock();
        try { return estado; } finally { lock.unlock(); }
    }

    private void registrarExito() {
        lock.lock();
        try {
            fallosConsecutivos = 0;
            estado = Estado.CERRADO;
        } finally {
            lock.unlock();
        }
    }

    private void registrarFallo() {
        lock.lock();
        try {
            fallosConsecutivos++;
            if (estado == Estado.SEMI_ABIERTO || fallosConsecutivos >= umbralFallos) {
                estado = Estado.ABIERTO;
                abiertoDesde = reloj.instant();
            }
        } finally {
            lock.unlock();
        }
    }
}
