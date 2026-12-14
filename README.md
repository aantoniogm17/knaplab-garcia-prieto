# KnapLab

Biblioteca en Java 21 para el problema de la mochila 0/1 (prácticas U1, U3 y U2: patrones de diseño,
clases internas y concurrencia).

## Módulos

- `knaplab-legacy`: clase monolítica `Optimizador` (grupo de control).
- `knaplab-core`: KnapLab, versión con patrones (`mx.tecnm.knaplab`).
- `knaplab-plugins`: algoritmos que el núcleo no conoce, cargados con `ServiceLoader`.
- `knaplab-bench`: benchmarks de JMH y programas de los experimentos 1 y 2.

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
| `IncumbenteEstresTest` | 8 hilos proponen a la vez a la incumbente compartida; las dos correcciones no pierden actualizaciones (U2 P1) |
| `PDParalela*Test` | Contrato, equivalencia con `pd` con 1, 2 y 8 hilos, límite de memoria y cancelación (U2 P2) |
| `RyPParalela*Test`, `ConteoNodosTest`, `ObservadoresParalelosTest` | Contrato, equivalencia con `rp`, mismos nodos con profundidad 0, cancelación y CSV de incumbentes con 8 hilos (U2 P3) |
| `Portafolio*Test` | Ganador, tiempo agotado, fallas de un exacto y ningún hilo sobrante (U2 P4) |
| `Cache*Test`, `BitacoraConcurrenteTest`, `TiempoConcurrenteTest` | Decoradores seguros entre hilos (U2 P5) |

`IncumbenteEstresTest` también puede correr contra la clase original de P1, que tiene los dos defectos
y por eso falla; ese caso no corre en `mvn verify`:

```bash
mvn -pl knaplab-core -am test -Dtest=IncumbenteEstresTest -Destres.original=true -Dsurefire.failIfNoSpecifiedTests=false
```

Con 200 repeticiones falló en 9 de 10 ejecuciones; las repeticiones se cambian con
`-Destres.repeticiones=1000`.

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

El Experimento 2 agrega 10 instancias de n = 500, R = 1000, clases NC y FC y semillas 1 a 5:

```bash
java -cp knaplab-core/target/classes mx.tecnm.knaplab.instancias.ConjuntoInstancias instancias exp2
```

La generación es determinista: la misma semilla produce siempre la misma instancia. La prueba
`ConjuntoInstanciasTest` comprueba que los 330 archivos existen y que leer cada uno y volver a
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

## Experimento 2

Mide la aceleración de la programación dinámica y de la ramificación y poda paralelas con p = 1, 2 y
4 hilos, los núcleos lógicos de la máquina de `resultados/maquina.txt`. Se corre en la misma
computadora que el Experimento 1, conectada a la corriente, sin suspensión y sin otros programas
abiertos. Desde la raíz del repositorio, en Git Bash o Linux:

```bash
mvn -DskipTests package
bash correr-exp2.sh            # todas las etapas, varias horas
bash correr-exp2.sh ryp        # una sola etapa: incumbente, calibracion, pd, ryp o analisis
```

| Etapa | Qué hace | Escribe en `resultados/` |
|---|---|---|
| `incumbente` | `IncumbenteBench` (P1) | `incumbente-bench.csv` |
| `calibracion` | Umbral de la PD con `pd-par-4`; `FiltroRyP`; profundidad 2 a 10 con `rp-par` y 4 hilos | `calibracion-pd.csv`, `exp2-instancias-ryp.txt`, `exp2-excluidas.txt`, `calibracion-ryp.txt`, `calibracion-ryp.csv`, `calibracion-elegida.txt` |
| `pd` | `Experimento2PD` con JMH y el umbral elegido | `exp2-pd-jmh.csv` |
| `ryp` | `Experimento2RyP` con `rp 1` y `rp-par` con 1, 2 y 4 hilos, con la profundidad elegida | `exp2-ryp.csv` |
| `analisis` | `python analisis/exp2.py` | `exp2-resumen.txt` |

`resultados/bitacora-exp2.txt` registra el inicio y el fin de cada paso. Los programas también se
pueden correr por separado:

```bash
java -jar knaplab-bench/target/benchmarks.jar IncumbenteBench -rf csv -rff resultados/incumbente-bench.csv
java -jar knaplab-bench/target/benchmarks.jar Experimento2PD -p umbral=U -rf csv -rff resultados/exp2-pd-jmh.csv
java -Xmx4g -cp knaplab-bench/target/benchmarks.jar mx.tecnm.knaplab.bench.FiltroRyP
java -Xmx4g -cp knaplab-bench/target/benchmarks.jar mx.tecnm.knaplab.bench.Experimento2RyP rp-par 4 6 resultados/exp2-instancias-ryp.txt resultados/exp2-ryp.csv
python analisis/exp2.py            # tabla_exp2.csv, fig_exp2_aceleracion.pdf, fig_exp2_nodos.pdf y tablas del anexo
python analisis/exp2.py --calibracion
```

`Experimento2RyP` agrega filas al final de su archivo de salida; `correr-exp2.sh` mueve el archivo
anterior a `.anterior` antes de empezar. El CSV de la calibración de la profundidad no tiene columna de
profundidad: `exp2.py` asigna 10 filas a cada profundidad en el orden 2, 4, 6, 8 y 10.

## Clases y roles

### Concurrencia (`mx.tecnm.knaplab.paralelo`)

| Clase | Rol |
|---|---|
| `Cancelacion`, `CanceladoException`, `SolverCancelable` | Cancelación cooperativa: el cálculo revisa la señal y lanza la excepción. `pd` y `rp` la implementan. |
| `IncumbenteCompartido` | Mejor solución compartida entre hilos, sin candados (`AtomicReference` y `compareAndExchange`). |
| `IncumbenteSincronizado` | La misma corrección con `synchronized`. |
| `PDParalela` | `"pd-par"`: las columnas de cada fila se calculan con Fork/Join (`FilaTask`) en el pool que recibe. |
| `RyPParalela` | `"rp-par"`: reparte los primeros niveles del árbol (`NodoTask`) y explora cada subárbol con `RamificacionPoda.explorarDesde`. |
| `NodoInicial`, `ResultadoRyP` | Nodo desde el que empieza una exploración; solución y nodos explorados. |
| `Portafolio`, `ResultadoPortafolio` | `"portafolio"`: lanza `pd`, `rp` y `voraz` a la vez con `CompletableFuture` y regresa el primer exacto o, al agotarse el tiempo, el voraz. |

Ningún solver paralelo usa `ForkJoinPool.commonPool()` ni `parallelStream`: reciben su pool, y quien
lo crea lo cierra. Los decoradores de tiempo, bitácora y caché son seguros entre hilos (P5).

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
