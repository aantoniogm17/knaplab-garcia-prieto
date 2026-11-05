"""Análisis complementario de E1a y E1d. Uso: python analisis/exp1_capas.py

La línea base del documento en PD es el legado, que mezcla dos efectos: la implementación de KnapLab
y las capas de indirección. Aquí se separan: cada capa se compara con directo y se desglosa por n y
clase. Escribe analisis/tabla_exp1_capas.csv y analisis/tabla_exp1_pd_por_grupo.csv.
"""
from exp1 import ANALISIS, tiempos


def traslapan(a, b):
    return a["score"] - a["error"] <= b["score"] + b["error"] and b["score"] - b["error"] <= a["score"] + a["error"]


def capas_frente_a_directo(archivo, experimento):
    datos = tiempos(archivo, "Experimento1APD", "variante")
    base = datos[datos["variante"] == "directo"].set_index("instancia")
    filas = []
    for variante in ("t1", "t2", "t3"):
        grupo = datos[datos["variante"] == variante]
        sobrecostos = []
        reales = 0
        for _, fila in grupo.iterrows():
            b = base.loc[fila["instancia"]]
            sobrecostos.append((fila["score"] - b["score"]) / b["score"] * 100)
            reales += not traslapan(fila, b)
        sobrecostos.sort()
        filas.append({
            "experimento": experimento,
            "variante": variante,
            "base": "directo",
            "mediana_pct": round((sobrecostos[9] + sobrecostos[10]) / 2, 2),
            "minimo_pct": round(sobrecostos[0], 2),
            "maximo_pct": round(sobrecostos[-1], 2),
            "instancias": len(grupo),
            "diferencia_real": reales,
        })
    return filas


def directo_por_grupo():
    datos = tiempos("exp1-E1a.csv", "Experimento1APD", "variante")
    base = datos[datos["variante"] == "legado"].set_index("instancia")
    filas = {}
    for _, fila in datos[datos["variante"] == "directo"].iterrows():
        clase, n = fila["instancia"].split("_")[:2]
        b = base.loc[fila["instancia"]]
        grupo = filas.setdefault((clase, n), {"sobrecostos": [], "reales": 0, "legado_us": []})
        grupo["sobrecostos"].append((fila["score"] - b["score"]) / b["score"] * 100)
        grupo["reales"] += not traslapan(fila, b)
        grupo["legado_us"].append(b["score"])
    salida = []
    for (clase, n), g in sorted(filas.items()):
        orden = sorted(g["sobrecostos"])
        salida.append({
            "clase": clase,
            "n": n,
            "legado_us_promedio": round(sum(g["legado_us"]) / len(g["legado_us"]), 1),
            "mediana_pct": round(orden[len(orden) // 2], 2),
            "minimo_pct": round(orden[0], 2),
            "maximo_pct": round(orden[-1], 2),
            "instancias": len(orden),
            "diferencia_real": g["reales"],
        })
    return salida


def main():
    import pandas as pd

    capas = pd.DataFrame(capas_frente_a_directo("exp1-E1a.csv", "E1a-PD") + capas_frente_a_directo("exp1-E1d.csv", "E1d-PD"))
    grupos = pd.DataFrame(directo_por_grupo())
    capas.to_csv(ANALISIS / "tabla_exp1_capas.csv", index=False)
    grupos.to_csv(ANALISIS / "tabla_exp1_pd_por_grupo.csv", index=False)
    print(capas.to_string(index=False))
    print()
    print(grupos.to_string(index=False))


if __name__ == "__main__":
    main()
