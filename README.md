# Java 21 Advanced

Exercises on modern Java (21): data-oriented modelling, concurrency with virtual threads, and custom stream collectors. Every topic is backed by JUnit 5 tests.

```bash
mvn test
```

## Contents

| Package | Topics |
|---|---|
| `modelado` | Algebraic data types with `sealed` interfaces and `record`s, pattern matching for `switch`, nested record patterns, `when` guards, an expression evaluator and simplifier, a `Resultado<T, E>` (Result) type |
| `concurrencia` | Virtual threads (`Executors.newVirtualThreadPerTaskExecutor`), bounded concurrency with `Semaphore`, per-task timeouts and cancellation, a thread-safe circuit breaker built on `ReentrantLock` (avoids pinning virtual threads) with an injectable `Clock` |
| `streams` | Custom `Collector.of` implementations (top-N with a bounded heap, single-pass mean/stddev using Welford's algorithm that is safe for parallel streams, fixed-size windows), `groupingBy` + `flatMapping` + `collectingAndThen`, local records |

## Requirements

- JDK 21+
- Maven 3.9+

## About this repository

This is a **reconstruction** of coursework I did in June–July 2026. The original code only lived on my machine and was lost when I reinstalled the operating system. Commit dates reflect when it was rebuilt, not when the courses were taken.

Source comments and identifiers are in Spanish.
