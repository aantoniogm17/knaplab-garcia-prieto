"""Análisis del Experimento 1. Uso: python analisis/exp1.py

Lee los cuatro CSV crudos de JMH en resultados/ y escribe en analisis/ las tablas y la figura.
Una diferencia es real solo si los intervalos [score - error, score + error] de la variante y de su
línea base no se traslapan en la misma instancia.
"""
from pathlib import Path

import matplotlib

matplotlib.use("Agg")
import matplotlib.pyplot as plt
import pandas as pd

RAIZ = Path(__file__).resolve().parent.parent
RESULTADOS = RAIZ / "resultados"
ANALISIS = RAIZ / "analisis"

# Experimento: (archivo, clase del benchmark, columna de la variante, línea base, orden de variantes)
EXPERIMENTOS = {
    "E1a-PD": ("exp1-E1a.csv", "Experimento1APD", "variante", "legado", ["directo", "t1", "t2", "t3"]),
    "E1a-RP": ("exp1-E1a.csv", "Experimento1ARP", "variante", "directo", ["t1", "t2", "t3"]),
    "E1b": ("exp1-E1b.csv", "Experimento1B", "tipos", "1", ["2", "4"]),
    "E1c": ("exp1-E1c.csv", "Experimento1C", "observadores", "0", ["1", "3", "3-cada-nodo"]),
    "E1d-PD": ("exp1-E1d.csv", "Experimento1APD", "variante", "legado", ["directo", "t1", "t2", "t3"]),
    "E1d-RP": ("exp1-E1d.csv", "Experimento1ARP", "variante", "directo", ["t1", "t2", "t3"]),
}
INSTANCIAS_ESPERADAS = {"E1a-PD": 20, "E1a-RP": 10, "E1b": 5, "E1c": 10, "E1d-PD": 20, "E1d-RP": 10}


def leer(archivo, clase):
    """Filas de una clase de benchmark, con y sin las métricas secundarias de -prof gc."""
    datos = pd.read_csv(RESULTADOS / archivo, dtype={"Param: tipos": str, "Param: observadores": str})
    datos = datos.rename(columns={"Score Error (99.9%)": "error", "Score": "score", "Param: instancia": "instancia"})
    return datos[datos["Benchmark"].str.contains(f".{clase}.", regex=False)]


def tiempos(archivo, clase, columna):
    datos = leer(archivo, clase)
    datos = datos[~datos["Benchmark"].str.contains(":", regex=False)]
    return datos[["instancia", f"Param: {columna}", "score", "error"]].rename(columns={f"Param: {columna}": "variante"})


def comparar(nombre):
    """Sobrecosto de cada variante frente a su línea base, por instancia."""
    archivo, clase, columna, base, variantes = EXPERIMENTOS[nombre]
    datos = tiempos(archivo, clase, columna)
    linea_base = datos[datos["variante"] == base].set_index("instancia")
    if len(linea_base) != INSTANCIAS_ESPERADAS[nombre]:
        raise ValueError(f"{nombre}: se esperaban {INSTANCIAS_ESPERADAS[nombre]} instancias y hay {len(linea_base)}")
    filas = []
    for variante in variantes:
        for _, fila in datos[datos["variante"] == variante].iterrows():
            b = linea_base.loc[fila["instancia"]]
            se_traslapan = fila["score"] - fila["error"] <= b["score"] + b["error"] and b["score"] - b["error"] <= fila["score"] + fila["error"]
            filas.append({
                "experimento": nombre,
                "variante": variante,
                "instancia": fila["instancia"],
                "sobrecosto_pct": (fila["score"] - b["score"]) / b["score"] * 100,
                "real": not se_traslapan,
            })
    return pd.DataFrame(filas)


def resumir(detalle):
    filas = []
    for (experimento, variante), grupo in detalle.groupby(["experimento", "variante"], sort=False):
        reales = grupo[grupo["real"]]
        filas.append({
            "experimento": experimento,
            "variante": variante,
            "mediana_pct": round(grupo["sobrecosto_pct"].median(), 2),
            "minimo_pct": round(grupo["sobrecosto_pct"].min(), 2),
            "maximo_pct": round(grupo["sobrecosto_pct"].max(), 2),
            "instancias": len(grupo),
            "diferencia_real": len(reales),
            "real_mas_lenta": int((reales["sobrecosto_pct"] > 0).sum()),
            "real_mas_rapida": int((reales["sobrecosto_pct"] < 0).sum()),
        })
    return pd.DataFrame(filas)


def memoria():
    """Memoria reservada por operación en E1a (filas gc.alloc.rate.norm), en bytes."""
    tablas = []
    for clase in ("Experimento1APD", "Experimento1ARP"):
        datos = leer("exp1-E1a.csv", clase)
        datos = datos[datos["Benchmark"].str.endswith("gc.alloc.rate.norm")]
        tablas.append(pd.DataFrame({
            "benchmark": clase,
            "instancia": datos["instancia"],
            "variante": datos["Param: variante"],
            "bytes_por_operacion": datos["score"].round(1),
            "error_99_9": datos["error"].round(1),
        }))
    return pd.concat(tablas, ignore_index=True)


def figura(resumen, destino):
    paneles = list(EXPERIMENTOS)
    fig, ejes = plt.subplots(2, 3, figsize=(11, 6), constrained_layout=True)
    for eje, nombre in zip(ejes.flat, paneles):
        grupo = resumen[resumen["experimento"] == nombre]
        posiciones = range(len(grupo))
        eje.bar(posiciones, grupo["mediana_pct"], color="#4C78A8")
        eje.vlines(posiciones, grupo["minimo_pct"], grupo["maximo_pct"], color="black", linewidth=1.5)
        eje.axhline(0, color="gray", linewidth=0.8)
        eje.set_xticks(list(posiciones), grupo["variante"], rotation=20)
        eje.set_title(f"{nombre} (base: {EXPERIMENTOS[nombre][3]})")
        eje.set_ylabel("Sobrecosto (%)")
    # Sin fecha de creación, para que regenerar la figura no cambie el archivo.
    fig.savefig(destino, metadata={"CreationDate": None})
    plt.close(fig)


def decidir(resumen):
    """Aplica la regla de decisión de cada hipótesis y devuelve el texto del resultado."""
    lineas = []
    e1a = resumen[resumen["experimento"].isin(["E1a-PD", "E1a-RP"])]
    sin_diferencia = e1a["diferencia_real"] * 2 < e1a["instancias"]
    h1 = bool(sin_diferencia.all())
    lineas.append(f"H1 {'se sostiene' if h1 else 'no se sostiene'}: una variante cumple si tiene diferencia real en menos de la mitad de sus instancias.")
    for _, f in e1a.iterrows():
        lineas.append(f"  {f['experimento']} {f['variante']}: diferencia real en {f['diferencia_real']} de {f['instancias']}")
    casos = [("E1b", "4"), ("E1c", "3-cada-nodo")]
    cumple = []
    for experimento, variante in casos:
        f = resumen[(resumen["experimento"] == experimento) & (resumen["variante"] == variante)].iloc[0]
        cumple.append(f["diferencia_real"] * 2 > f["instancias"])
        lineas.append(f"  {experimento} {variante}: diferencia real en {f['diferencia_real']} de {f['instancias']} ({f['real_mas_lenta']} más lentas, {f['real_mas_rapida']} más rápidas)")
    h2 = any(cumple)
    lineas.insert(len(e1a) + 1, f"H2 {'se sostiene' if h2 else 'no se sostiene'}: basta que un caso tenga diferencia real en más de la mitad de sus instancias.")
    return "\n".join(lineas)


def main():
    detalle = pd.concat([comparar(nombre) for nombre in EXPERIMENTOS], ignore_index=True)
    resumen = resumir(detalle)
    resumen.to_csv(ANALISIS / "tabla_exp1.csv", index=False)
    memoria().to_csv(ANALISIS / "tabla_exp1_memoria.csv", index=False)
    figura(resumen, ANALISIS / "fig_exp1_sobrecosto.pdf")
    print(resumen.to_string(index=False))
    print()
    print(decidir(resumen))


if __name__ == "__main__":
    main()
