# KnapLab

Biblioteca en Java 21 para el problema de la mochila 0/1 (Práctica U1 — Patrones de diseño).

## Módulos

- `knaplab-legacy`: clase monolítica `Optimizador` (grupo de control).
- `knaplab-core`: KnapLab, versión con patrones (`mx.tecnm.knaplab`).
- `knaplab-plugins`: algoritmos que el núcleo no conoce, cargados con `ServiceLoader`.
- `knaplab-bench`: benchmarks de JMH del Experimento 1.

## Requisitos

- JDK 21
- Maven 3.9+
- Para las métricas: [CK](https://github.com/mauricioaniche/ck), compilado desde su código fuente, porque la versión 0.7.0 de Maven Central ignora los `record`
- Para los diagramas: [PlantUML](https://plantuml.com) y Graphviz

## Comandos

```bash
mvn verify                       # compilar, probar y generar cobertura
mvn -pl knaplab-core -am test    # solo pruebas de knaplab-core
```

`mvn verify` tarda alrededor de un minuto y medio, sobre todo por la fuerza bruta en las pruebas de
las 1000 instancias. El reporte de cobertura queda en `knaplab-core/target/site/jacoco/index.html`.

Métricas de diseño, donde `ck.jar` es el archivo `*-jar-with-dependencies.jar` de CK:

```bash
java -jar ck.jar knaplab-legacy/src/main/java false 0 false docs/metricas/legacy/
java -jar ck.jar knaplab-core/src/main/java false 0 false docs/metricas/core/
```

Diagramas, que producen los PNG junto a cada archivo `.puml`:

```bash
java -jar plantuml.jar -charset UTF-8 -tpng docs/diagramas/clases.puml docs/diagramas/secuencia.puml
```

## Pruebas

| Pruebas | Qué comprueban |
|---|---|
| `OptimizadorCaracterizacionTest`, `OptimizadorDefectosTest` | Comportamiento y defectos corregidos del código legado (B3 y B2) |
| `CaracterizacionTest` | Las mismas 30 pruebas de caracterización, sobre la API de KnapLab (B4) |
| `ContratoSolverTest` y sus subclases | Reglas de la API para cada implementación de `Solver` en 1000 instancias (C4) |
| `OptimalidadTest` | `pd`, `rp` y `externo` igualan a la fuerza bruta; `voraz` no la supera (C4) |
| `EquivalenciaLegadoTest` | El legado y KnapLab dan el mismo valor en 1000 instancias (C4) |

## Instancias de prueba

La carpeta `instancias/` contiene el conjunto fijo del artículo: 320 instancias generadas según las
clases de Pisinger (2005), con n ∈ {20, 50, 100, 200}, R ∈ {100, 1000}, las clases NC, DC, FC y SS,
y semillas 1 a 10. Cada archivo se llama `CLASE_nN_rR_sSEMILLA.csv` (por ejemplo,
`FC_n100_r1000_s7.csv`); su primera línea es `n,C` y cada línea siguiente es `peso,valor`.

Para volver a generarlas, desde la carpeta raíz del proyecto:

```bash
mvn -pl knaplab-core -am compile
java -cp knaplab-core/target/classes mx.tecnm.knaplab.instancias.ConjuntoInstancias instancias
```

La generación es determinista: la misma semilla produce siempre la misma instancia. La prueba
`ConjuntoInstanciasTest` comprueba que los 320 archivos existen y que leer cada uno y volver a
generarlo con sus parámetros produce la misma instancia.

## Experimento 1

Los benchmarks de JMH están en `knaplab-bench`. La corrida completa tarda unas 5 horas y debe hacerse
en una sola computadora, conectada a la corriente, sin suspensión y sin otros programas abiertos.
Desde la raíz del repositorio, en Git Bash o Linux:

```bash
mvn -DskipTests package
java -jar knaplab-bench/target/benchmarks.jar -l    # lista los benchmarks
bash correr-exp1.sh                                 # escribe resultados/exp1-E1a.csv a exp1-E1d.csv
```

Cada CSV se escribe al terminar su comando; `resultados/bitacora-exp1.txt` registra el inicio y el fin de
cada uno. La máquina usada está descrita en `resultados/maquina.txt`.

El análisis produce las tablas y la figura en `analisis/` y decide las hipótesis:

```bash
python -m pip install -r analisis/requirements.txt
python analisis/exp1.py          # tablas, figura y decisión de H1 y H2
python analisis/exp1_capas.py    # cada capa frente a directo y PD por n y clase
```

La comparación de los criterios del voraz se genera con:

```bash
java -cp knaplab-bench/target/benchmarks.jar mx.tecnm.knaplab.bench.ComparaCriterios
```

## Clases y roles

El diagrama está en `docs/diagramas/clases.png` (fuente: `clases.puml`).

### API mínima (`mx.tecnm.knaplab`)

| Clase | Rol |
|---|---|
| `Articulo` | Un artículo de la mochila: `id`, `peso` y `valor`. Valida peso > 0 y valor >= 0. |
| `Instancia` | El problema por resolver: capacidad y lista inmutable de artículos. |
| `Instancia.Builder` | Patrón **Builder**: valida los datos, asigna los `id` y crea la `Instancia`. |
| `Solucion` | El resultado de un algoritmo: `id` elegidos en orden ascendente, valor y peso totales. |
| `Solver` | Interfaz común de todos los algoritmos; es la abstracción del patrón **Strategy**. |
| `KnapLabException` | Única excepción propia, no verificada; indica que un algoritmo no puede atender una petición. |

### Algoritmos (`mx.tecnm.knaplab.algoritmos`)

| Clase | Rol |
|---|---|
| `Voraz` | Estrategias `"voraz"`, `"voraz-valor"` y `"voraz-peso"`: ordena con un criterio y toma lo que quepa. Rápida, no siempre óptima. |
| `CriteriosVoraz` | Los tres criterios de orden del voraz, como `Comparator`. |
| `ProgramacionDinamica` | Estrategia `"pd"`: tabla completa de (n+1)×(C+1). Exacta. |
| `FuerzaBruta` | Estrategia `"fb"`: prueba todos los subconjuntos. Solo oráculo de pruebas, con n <= 20. |
| `RamificacionPoda` | Estrategia `"rp"`: búsqueda en profundidad con poda por cota de Dantzig. Exacta; reporta los nodos explorados y avisa a sus observadores. |
| `RegistroSolvers` | Patrón **Factory Method**: crea solvers por nombre, sin `if` ni `switch`; `cargarPlugins()` agrega los que encuentra `ServiceLoader`. |

### Observer (`mx.tecnm.knaplab`)

| Clase | Rol |
|---|---|
| `ObservadorBusqueda` | Quien quiere seguir el avance de la ramificación y poda; recibe cada evento. |
| `EventoBusqueda` | Interfaz `sealed`: conjunto cerrado de eventos posibles. |
| `NuevaIncumbente` | Evento: la búsqueda encontró una solución mejor que la anterior; lleva su valor y sus `id`. |
| `Progreso` | Evento de progreso: se emite cada 10 000 nodos explorados, con el total acumulado. |
| `ExportadorIncumbentesCsv` | Observador que escribe cada `NuevaIncumbente` en un CSV. |

### Decorator (`mx.tecnm.knaplab.decoradores`)

Cada decorador implementa `Solver` y envuelve a otro `Solver`, de modo que pueden anidarse en cualquier orden.

| Clase | Rol |
|---|---|
| `DecoradorSolver` | Clase base: guarda el `Solver` envuelto y le delega la llamada. |
| `DecoradorTiempo` | Mide el tiempo de ejecución de cada llamada. |
| `DecoradorBitacora` | Registra cada llamada en una bitácora. |
| `DecoradorCache` | Guarda la solución por instancia; si se repite la instancia, no vuelve a calcularla. |

### Adapter (`mx.tecnm.knaplab.externo`)

| Clase | Rol |
|---|---|
| `SolverExternoILP` | Biblioteca de terceros del enunciado; no se modifica y su interfaz no es compatible con `Solver`. |
| `AdaptadorSolverExterno` | Patrón **Adapter**, estrategia `"externo"`: traduce entre `Solver` y `SolverExternoILP`, incluidos sus errores. |

### Plugins (módulo `knaplab-plugins`)

| Clase | Rol |
|---|---|
| `VorazMejorado` | Estrategia `"voraz-mejorado"`: la mejor entre el voraz y el artículo de mayor valor que quepa. Garantiza la mitad del óptimo. El núcleo no la conoce: la encuentra `ServiceLoader`. |

### Instancias (`mx.tecnm.knaplab.instancias`)

| Clase | Rol |
|---|---|
| `ClaseInstancia` | Las cuatro clases de Pisinger: NC, DC, FC y SS. |
| `Generador` | Crea instancias reproducibles a partir de n, R, clase y semilla. |
| `ArchivoInstancias` | Lee y escribe instancias en CSV. |
| `ConjuntoInstancias` | Define y genera el conjunto fijo de 320 instancias. |
| `ArchivoInstancias.Parametros` | Los parámetros de una instancia, recuperables desde el nombre de su archivo. |
