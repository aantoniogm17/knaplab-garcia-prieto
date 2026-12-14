"""Análisis del Experimento 2: recuperación por paralelismo. Uso: python analisis/exp2.py

Lee resultados/exp2-pd-jmh.csv (JMH) y resultados/exp2-ryp.csv (programa propio) y escribe en
analisis/ la tabla, las dos figuras y las tablas auxiliares del anexo.

Por instancia y variante se toma la mediana del tiempo (en JMH, el score ya es el promedio de las
mediciones). T1 es la versión paralela con 1 hilo, para que la aceleración mida solo el efecto de los
hilos:

    S(p) = T1 / Tp      E(p) = S(p) / p      e(p) = (1/S(p) - 1/p) / (1 - 1/p)      A(p) = Tbase / Tp

e(p) es la fracción serial de Karp y Flatt (solo p >= 2) y A(p) la aceleración absoluta frente a la
línea base: el legado para la programación dinámica y "rp" secuencial para la ramificación y poda.
Las ejecuciones que agotaron el límite cuentan como 30 segundos.

Punto de equilibrio: el menor p con mediana de A(p) entre instancias mayor que 1 y prueba de rangos
con signo de Wilcoxon, pareada por instancia, que indica Tp < Tbase con p < 0.05.

Con --calibracion solo imprime el umbral y la profundidad de menor tiempo, a partir de
resultados/calibracion-pd.csv y resultados/calibracion-ryp.csv.
"""
import argparse
from pathlib import Path

import matplotlib

matplotlib.use("Agg")
import matplotlib.pyplot as plt
import pandas as pd
from scipy.stats import wilcoxon

RAIZ = Path(__file__).resolve().parent.parent
LIMITE_MS = 30_000.0
ALFA = 0.05
PROFUNDIDADES_CALIBRACION = [2, 4, 6, 8, 10]
REPETICIONES = 10

# Algoritmo: (variante paralela, variante secuencial, línea base)
ALGORITMOS = {
    "PD": ("pd-par", "pd", "legado"),
    "RyP": ("rp-par", "rp", "rp"),
}


def partes_de(instancia):
    """Clase y n a partir del nombre, por ejemplo FC_n200_r1000_s1 -> ("FC", 200)."""
    clase, n, _, _ = instancia.split("_")
    return clase, int(n[1:])


def leer_pd(archivo):
    """Una fila por instancia y variante: tiempo en ms, con p y la variante sin el sufijo de hilos."""
    datos = pd.read_csv(archivo)
    datos = datos.rename(columns={"Score": "tiempo_ms", "Param: instancia": "instancia", "Param: variante": "nombre"})
    datos = datos[datos["Benchmark"].str.endswith("Experimento2PD.resolver")]
    filas = []
    for _, fila in datos.iterrows():
        nombre = fila["nombre"]
        if nombre.startswith("pd-par-"):
            variante, p = "pd-par", int(nombre.rsplit("-", 1)[1])
        else:
            variante, p = nombre, 1
        filas.append({"algoritmo": "PD", "instancia": fila["instancia"], "variante": variante, "p": p,
                      "tiempo_ms": fila["tiempo_ms"], "agotaron": 0, "ejecuciones": 1})
    return pd.DataFrame(filas)


def leer_ryp_crudo(archivo):
    datos = pd.read_csv(archivo, dtype={"agoto_limite": str})
    datos["agoto_limite"] = datos["agoto_limite"].str.lower() == "true"
    # Las ejecuciones que agotaron el límite ya traen tiempo_ms = 30000; se fuerza por si acaso.
    datos.loc[datos["agoto_limite"], "tiempo_ms"] = LIMITE_MS
    return datos


def leer_ryp(archivo):
    """Una fila por instancia y variante: mediana del tiempo de las 10 repeticiones."""
    datos = leer_ryp_crudo(archivo)
    resumen = (datos.groupby(["instancia", "variante", "hilos"])
               .agg(tiempo_ms=("tiempo_ms", "median"), agotaron=("agoto_limite", "sum"),
                    ejecuciones=("agoto_limite", "size"))
               .reset_index().rename(columns={"hilos": "p"}))
    resumen["algoritmo"] = "RyP"
    return resumen


def metricas(tiempos):
    """S, E, e y A por instancia para cada fila, frente a T1 paralela y a la línea base."""
    filas = []
    for algoritmo, (paralela, secuencial, base) in ALGORITMOS.items():
        datos = tiempos[tiempos["algoritmo"] == algoritmo]
        for instancia, grupo in datos.groupby("instancia"):
            clase, n = partes_de(instancia)
            t_base = grupo[(grupo["variante"] == base)]["tiempo_ms"]
            t_1 = grupo[(grupo["variante"] == paralela) & (grupo["p"] == 1)]["tiempo_ms"]
            if t_base.empty or t_1.empty:
                raise ValueError(f"{algoritmo} {instancia}: falta la línea base o la versión paralela con 1 hilo")
            t_base, t_1 = t_base.iloc[0], t_1.iloc[0]
            for _, fila in grupo.iterrows():
                p, t_p = fila["p"], fila["tiempo_ms"]
                es_paralela = fila["variante"] == paralela
                s = t_1 / t_p if es_paralela else None
                filas.append({
                    "algoritmo": algoritmo, "n": n, "clase": clase, "instancia": instancia,
                    "variante": fila["variante"], "p": p, "T_ms": t_p,
                    "S": s, "E": s / p if es_paralela else None,
                    "e": (1 / s - 1 / p) / (1 - 1 / p) if es_paralela and p >= 2 else None,
                    "A": t_base / t_p,
                    "agotaron": int(fila["agotaron"]), "ejecuciones": int(fila["ejecuciones"]),
                })
    return pd.DataFrame(filas)


def orden_variantes(algoritmo):
    paralela, secuencial, base = ALGORITMOS[algoritmo]
    return [v for v in [base, secuencial, paralela] if v] if base != secuencial else [secuencial, paralela]


def tabla(detalle):
    """Por algoritmo, n, clase, variante y p: medianas entre instancias y ejecuciones que agotaron el límite."""
    tabla = (detalle.groupby(["algoritmo", "n", "clase", "variante", "p"])
             .agg(instancias=("instancia", "nunique"), T_mediana_ms=("T_ms", "median"),
                  S=("S", "median"), E=("E", "median"), e=("e", "median"), A=("A", "median"),
                  agotaron=("agotaron", "sum"), ejecuciones=("ejecuciones", "sum"))
             .reset_index())
    tabla["orden"] = tabla.apply(lambda f: orden_variantes(f["algoritmo"]).index(f["variante"]), axis=1)
    tabla = tabla.sort_values(["algoritmo", "n", "clase", "orden", "p"]).drop(columns="orden")
    tabla["nota"] = tabla["agotaron"].apply(lambda k: "agotadas cuentan como 30 s" if k > 0 else "")
    return tabla.round({"T_mediana_ms": 3, "S": 3, "E": 3, "e": 4, "A": 3})


def equilibrio(detalle, por_tamano=False):
    """Menor p con mediana de A(p) > 1 y Wilcoxon (Tbase > Tp) con p < 0.05; uno por algoritmo (y n)."""
    filas = []
    claves = ["algoritmo", "n"] if por_tamano else ["algoritmo"]
    for llave, datos in detalle.groupby(claves):
        llave = llave if isinstance(llave, tuple) else (llave,)
        algoritmo = llave[0]
        paralela, _, base = ALGORITMOS[algoritmo]
        t_base = datos[datos["variante"] == base].set_index("instancia")["T_ms"]
        alcanzado = None
        for p in sorted(datos[datos["variante"] == paralela]["p"].unique()):
            t_p = datos[(datos["variante"] == paralela) & (datos["p"] == p)].set_index("instancia")["T_ms"]
            pares = pd.concat([t_base.rename("base"), t_p.rename("tp")], axis=1, join="inner")
            a = pares["base"] / pares["tp"]
            if (pares["base"] - pares["tp"]).abs().sum() == 0:
                valor_p = 1.0
            else:
                valor_p = wilcoxon(pares["base"], pares["tp"], alternative="greater").pvalue
            cumple = a.median() > 1 and valor_p < ALFA
            if cumple and alcanzado is None:
                alcanzado = p
            fila = dict(zip(claves, llave))
            fila.update({"p": p, "instancias": len(pares), "A_mediana": round(a.median(), 3),
                         "wilcoxon_p": valor_p, "cumple": cumple})
            filas.append(fila)
        for fila in filas:
            if all(fila[c] == v for c, v in zip(claves, llave)):
                fila["punto_equilibrio"] = alcanzado if alcanzado is not None else "no se alcanza"
    return pd.DataFrame(filas)


def figura_aceleracion(detalle, destino):
    fig, eje = plt.subplots(figsize=(6, 4), constrained_layout=True)
    estilos = {"PD": "-", "RyP": "--"}
    marcas = {200: "o", 500: "s", 50: "^", 100: "D"}
    colores = {("PD", 200): "#4C78A8", ("PD", 500): "#1F3B5C", ("RyP", 50): "#E45756", ("RyP", 100): "#8C1C13"}
    todos_p = set()
    for algoritmo, (paralela, _, _) in ALGORITMOS.items():
        datos = detalle[(detalle["algoritmo"] == algoritmo) & (detalle["variante"] == paralela)]
        for n, grupo in datos.groupby("n"):
            curva = grupo.groupby("p")["A"].median()
            todos_p.update(curva.index)
            eje.plot(curva.index, curva.values, estilos[algoritmo], marker=marcas.get(n, "o"),
                     color=colores.get((algoritmo, n)), label=f"{algoritmo}, n = {n}")
    eje.axhline(1, color="gray", linewidth=1, linestyle=":")
    eje.annotate("A(p) = 1: punto de equilibrio", xy=(max(todos_p), 1), xytext=(0, -4), textcoords="offset points",
                 ha="right", va="top", fontsize=8, color="gray")
    eje.set_xscale("log", base=2)
    eje.set_xticks(sorted(todos_p))
    eje.set_xticklabels([str(p) for p in sorted(todos_p)])
    eje.set_xlabel("Hilos p")
    eje.set_ylabel("Aceleración absoluta A(p) (mediana)")
    eje.legend(fontsize=8)
    fig.savefig(destino, metadata={"CreationDate": None})
    plt.close(fig)


def nodos_relativos(crudo):
    """Nodos de cada ejecución de rp-par entre la mediana de nodos de "rp" en la misma instancia."""
    terminadas = crudo[~crudo["agoto_limite"]]
    referencia = terminadas[terminadas["variante"] == "rp"].groupby("instancia")["nodos"].median()
    paralela = terminadas[terminadas["variante"] == "rp-par"].copy()
    paralela = paralela[paralela["instancia"].isin(referencia.index)]
    paralela["relativo"] = paralela["nodos"] / paralela["instancia"].map(referencia)
    paralela["clase"] = paralela["instancia"].map(lambda i: partes_de(i)[0])
    return paralela


def figura_nodos(crudo, destino):
    paralela = nodos_relativos(crudo)
    clases = sorted(paralela["clase"].unique())
    fig, ejes = plt.subplots(1, len(clases), figsize=(3.2 * len(clases), 3.6), sharey=True,
                             constrained_layout=True, squeeze=False)
    for eje, clase in zip(ejes[0], clases):
        datos = paralela[paralela["clase"] == clase]
        hilos = sorted(datos["hilos"].unique())
        eje.boxplot([datos[datos["hilos"] == p]["relativo"] for p in hilos], tick_labels=[str(p) for p in hilos])
        eje.axhline(1, color="gray", linewidth=1, linestyle=":")
        eje.set_title(f"Clase {clase}")
        eje.set_xlabel("Hilos p")
    ejes[0][0].set_ylabel('Nodos de "rp-par" / nodos de "rp"')
    fig.savefig(destino, metadata={"CreationDate": None})
    plt.close(fig)


def tabla_nodos(crudo):
    """Mediana, mínimo y máximo de nodos por instancia y variante, para la evidencia de I2."""
    terminadas = crudo[~crudo["agoto_limite"]]
    return (terminadas.groupby(["instancia", "variante", "hilos"])["nodos"]
            .agg(nodos_mediana="median", nodos_min="min", nodos_max="max").reset_index())


def calibracion(resultados):
    """Umbral de la PD y profundidad de la RyP con menor tiempo; devuelve dos tablas."""
    pd_cal = pd.read_csv(resultados / "calibracion-pd.csv")
    pd_cal = pd_cal.rename(columns={"Score": "tiempo_ms", "Score Error (99.9%)": "error_ms", "Param: umbral": "umbral"})
    pd_cal = pd_cal[["umbral", "tiempo_ms", "error_ms"]].sort_values("umbral")
    ryp = leer_ryp_crudo(resultados / "calibracion-ryp.csv")
    esperadas = len(PROFUNDIDADES_CALIBRACION) * REPETICIONES
    if len(ryp) != esperadas:
        raise ValueError(f"calibracion-ryp.csv debe tener {esperadas} filas, una corrida por profundidad en orden; tiene {len(ryp)}")
    # El CSV no tiene columna de profundidad: las corridas se hicieron en este orden, 10 filas cada una.
    ryp["profundidad"] = [PROFUNDIDADES_CALIBRACION[i // REPETICIONES] for i in range(len(ryp))]
    ryp_cal = (ryp.groupby("profundidad")
               .agg(instancia=("instancia", "first"), hilos=("hilos", "first"), mediana_ms=("tiempo_ms", "median"),
                    nodos_mediana=("nodos", "median"), agotaron=("agoto_limite", "sum"))
               .reset_index())
    return pd_cal, ryp_cal


def main():
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--calibracion", action="store_true", help="solo imprime el umbral y la profundidad elegidos")
    parser.add_argument("--resultados", type=Path, default=RAIZ / "resultados")
    parser.add_argument("--analisis", type=Path, default=RAIZ / "analisis")
    args = parser.parse_args()

    if args.calibracion:
        pd_cal, ryp_cal = calibracion(args.resultados)
        print(f"umbral={int(pd_cal.loc[pd_cal['tiempo_ms'].idxmin(), 'umbral'])}")
        print(f"profundidad={int(ryp_cal.loc[ryp_cal['mediana_ms'].idxmin(), 'profundidad'])}")
        return

    args.analisis.mkdir(parents=True, exist_ok=True)
    crudo_ryp = leer_ryp_crudo(args.resultados / "exp2-ryp.csv")
    tiempos = pd.concat([leer_pd(args.resultados / "exp2-pd-jmh.csv"), leer_ryp(args.resultados / "exp2-ryp.csv")],
                        ignore_index=True)
    detalle = metricas(tiempos)
    resumen = tabla(detalle)
    resumen.to_csv(args.analisis / "tabla_exp2.csv", index=False)
    detalle.round(4).to_csv(args.analisis / "tabla_exp2_instancias.csv", index=False)
    tabla_nodos(crudo_ryp).to_csv(args.analisis / "tabla_exp2_nodos.csv", index=False)

    puntos = pd.concat([equilibrio(detalle).assign(n="todos"), equilibrio(detalle, por_tamano=True)], ignore_index=True)
    puntos = puntos[["algoritmo", "n", "p", "instancias", "A_mediana", "wilcoxon_p", "cumple", "punto_equilibrio"]]
    puntos.to_csv(args.analisis / "equilibrio_exp2.csv", index=False)

    agotadas = crudo_ryp.groupby(["variante", "hilos"])["agoto_limite"].agg(["sum", "size"]).reset_index()
    agotadas.columns = ["variante", "hilos", "agotaron", "ejecuciones"]

    figura_aceleracion(detalle, args.analisis / "fig_exp2_aceleracion.pdf")
    figura_nodos(crudo_ryp, args.analisis / "fig_exp2_nodos.pdf")

    pd.set_option("display.width", 160)
    print(resumen.to_string(index=False))
    print("\nPunto de equilibrio:")
    print(puntos.to_string(index=False))
    print("\nEjecuciones de la ramificación y poda que agotaron el límite de 30 s:")
    print(agotadas.to_string(index=False))

    if (args.resultados / "calibracion-pd.csv").exists() and (args.resultados / "calibracion-ryp.csv").exists():
        pd_cal, ryp_cal = calibracion(args.resultados)
        pd_cal.round(3).to_csv(args.analisis / "tabla_exp2_calibracion_pd.csv", index=False)
        ryp_cal.to_csv(args.analisis / "tabla_exp2_calibracion_ryp.csv", index=False)
        print("\nCalibración del umbral (PD):")
        print(pd_cal.to_string(index=False))
        print("\nCalibración de la profundidad (RyP):")
        print(ryp_cal.to_string(index=False))


if __name__ == "__main__":
    main()
