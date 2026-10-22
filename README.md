# KnapLab

Biblioteca en Java 21 para el problema de la mochila 0/1 (Práctica U1 — Patrones de diseño).

## Módulos

- `knaplab-legacy`: clase monolítica `Optimizador` (grupo de control).
- `knaplab-core`: KnapLab, versión con patrones (`mx.tecnm.knaplab`).

## Requisitos

- JDK 21
- Maven 3.9+

## Comandos

```bash
mvn verify                       # compilar, probar y generar cobertura
mvn -pl knaplab-core -am test    # solo pruebas de knaplab-core
```
