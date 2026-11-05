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

## Clases y roles

El diagrama está en `docs/diagramas/clases.png` (fuente: `clases.puml`). Las clases marcadas como
*planeada* todavía no existen; se agregan en la Parte C.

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
| `Voraz` | Estrategia `"voraz"`: toma artículos por razón valor/peso descendente. Rápida, no siempre óptima. |
| `ProgramacionDinamica` | Estrategia `"pd"`: tabla completa de (n+1)×(C+1). Exacta. |
| `FuerzaBruta` | Estrategia `"fb"`: prueba todos los subconjuntos. Solo oráculo de pruebas, con n <= 20. |
| `RamificacionPoda` (planeada) | Estrategia `"rp"`: búsqueda en profundidad con poda por cota de Dantzig. Exacta; reporta los nodos explorados y avisa a sus observadores. |
| `RegistroSolvers` | Patrón **Factory Method**: crea solvers por nombre, sin `if` ni `switch`. |

### Observer (`mx.tecnm.knaplab.observador`, planeado)

| Clase | Rol |
|---|---|
| `ObservadorBusqueda` | Quien quiere seguir el avance de la ramificación y poda; recibe cada evento. |
| `EventoBusqueda` | Interfaz `sealed`: conjunto cerrado de eventos posibles. |
| `MejorSolucionEncontrada` | Evento: la búsqueda encontró una solución mejor que la anterior. |
| `NodosExplorados` | Evento de progreso: se emite cada 10 000 nodos explorados. |

### Decorator (`mx.tecnm.knaplab.decoradores`, planeado)

Cada decorador implementa `Solver` y envuelve a otro `Solver`, de modo que pueden anidarse en cualquier orden.

| Clase | Rol |
|---|---|
| `DecoradorSolver` | Clase base: guarda el `Solver` envuelto y le delega la llamada. |
| `DecoradorTiempo` | Mide el tiempo de ejecución de cada llamada. |
| `DecoradorBitacora` | Registra cada llamada en una bitácora. |
| `DecoradorCache` | Guarda la solución por instancia; si se repite la instancia, no vuelve a calcularla. |

### Adapter (`mx.tecnm.knaplab.externo`, planeado)

| Clase | Rol |
|---|---|
| `SolverExternoILP` | Biblioteca de terceros del enunciado; no se modifica y su interfaz no es compatible con `Solver`. |
| `AdaptadorSolverExterno` | Patrón **Adapter**, estrategia `"externo"`: traduce entre `Solver` y `SolverExternoILP`, incluidos sus errores. |

### Instancias (`mx.tecnm.knaplab.instancias`)

| Clase | Rol |
|---|---|
| `ClaseInstancia` | Las cuatro clases de Pisinger: NC, DC, FC y SS. |
| `Generador` | Crea instancias reproducibles a partir de n, R, clase y semilla. |
| `ArchivoInstancias` | Lee y escribe instancias en CSV; genera el conjunto fijo de 320 instancias. |
| `ArchivoInstancias.Parametros` | Los parámetros de una instancia, recuperables desde el nombre de su archivo. |
