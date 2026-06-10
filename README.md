# Java avanzado (Java 21)

```bash
mvn test
```

| Paquete | Temas |
|---|---|
| `modelado` | Tipos algebraicos con `sealed` + `record`, pattern matching en `switch`, record patterns anidados, guardas `when`, tipo `Resultado<T, E>` |
| `concurrencia` | Virtual threads (`newVirtualThreadPerTaskExecutor`), control de concurrencia con `Semaphore`, timeouts y cancelación, circuit breaker con `ReentrantLock` (evita *pinning* de virtual threads) |
| `streams` | `Collector.of` propios (top-N con heap, estadísticas de Welford paralelizables, ventanas), `groupingBy` + `flatMapping` + `collectingAndThen`, records locales |
