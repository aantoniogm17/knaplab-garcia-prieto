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

## Instancias de prueba

La carpeta `instancias/` contiene el conjunto fijo del artículo: 320 instancias generadas según las
clases de Pisinger (2005), con n ∈ {20, 50, 100, 200}, R ∈ {100, 1000}, las clases NC, DC, FC y SS,
y semillas 1 a 10. Cada archivo se llama `CLASE_nN_rR_sSEMILLA.csv` (por ejemplo,
`FC_n100_r1000_s7.csv`); su primera línea es `n,C` y cada línea siguiente es `peso,valor`.

Para volver a generarlas, desde la carpeta raíz del proyecto:

```bash
mvn -pl knaplab-core -am compile
java -cp knaplab-core/target/classes mx.tecnm.knaplab.instancias.ArchivoInstancias instancias
```

La generación es determinista: la misma semilla produce siempre la misma instancia. La prueba
`ConjuntoInstanciasTest` comprueba que los 320 archivos existen y que leer cada uno y volver a
generarlo con sus parámetros produce la misma instancia.
