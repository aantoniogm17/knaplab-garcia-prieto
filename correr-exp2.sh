#!/usr/bin/env bash
# Corre todo el Experimento 2 de la Práctica U2 (varias horas). Desde la raíz del repositorio, con
# Git Bash o Linux:
#   mvn -DskipTests package
#   ./correr-exp2.sh            # todas las etapas, en orden
#   ./correr-exp2.sh ryp        # solo una etapa: incumbente, calibracion, pd, ryp o analisis
#   ./correr-exp2.sh resto      # todo menos incumbente
# La máquina debe ser la del Experimento 1, conectada a la corriente, sin suspensión y sin otros
# programas abiertos. P_MAX es el número de núcleos lógicos (4 en esta máquina): se mide con
# p = 1, 2 y 4, porque con más hilos que núcleos la aceleración no es interpretable.
set -u

ETAPA="${1:-todo}"
P_MAX="${P_MAX:-4}"
JAVA="java"
if [ -n "${JAVA_HOME:-}" ]; then
    JAVA="$JAVA_HOME/bin/java"
fi
if ! "$JAVA" -version 2>&1 | head -1 | grep -q '"21\.'; then
    echo "Se requiere Java 21; se encontró:"
    "$JAVA" -version
    exit 1
fi
PYTHON=""
for candidato in python python3 py; do
    if "$candidato" -c "import scipy, pandas, matplotlib" >/dev/null 2>&1; then
        PYTHON="$candidato"
        break
    fi
done
if [ -z "$PYTHON" ]; then
    echo "No se encontró Python con scipy, pandas y matplotlib: python -m pip install -r analisis/requirements.txt"
    exit 1
fi

JAR=knaplab-bench/target/benchmarks.jar
if [ ! -f "$JAR" ]; then
    echo "No existe $JAR; primero ejecuta: mvn -DskipTests package"
    exit 1
fi

mkdir -p resultados
BITACORA=resultados/bitacora-exp2.txt
# Función y no variable: la ruta de Java puede tener espacios, como C:\Program Files.
ryp() {
    "$JAVA" -Xmx4g -cp "$JAR" mx.tecnm.knaplab.bench.Experimento2RyP "$@"
}

falla() {
    echo "ERROR: $1" | tee -a "$BITACORA"
    exit 1
}

marca() {
    echo "=== $1 $(date '+%Y-%m-%d %H:%M:%S')" | tee -a "$BITACORA"
}

# Guarda una copia de un archivo de resultados antes de reescribirlo, porque Experimento2RyP agrega filas.
apartar() {
    if [ -f "$1" ]; then
        mv "$1" "$1.anterior"
        echo "Se movió $1 a $1.anterior" | tee -a "$BITACORA"
    fi
}

hilos() {
    local p=1
    while [ "$p" -le "$P_MAX" ]; do
        echo "$p"
        p=$((p * 2))
    done
}

etapa_incumbente() {
    marca "P1 IncumbenteBench: inicio"
    "$JAVA" -jar "$JAR" IncumbenteBench -rf csv -rff resultados/incumbente-bench.csv
    marca "P1 IncumbenteBench: fin, código $?"
}

etapa_calibracion() {
    marca "Paso 2.1 umbral de la PD: inicio"
    "$JAVA" -jar "$JAR" Experimento2PD -p instancia=FC_n200_r1000_s1 -p variante=pd-par-"$P_MAX" \
        -p umbral=256,1024,4096,16384 -wi 1 -i 3 -f 1 -rf csv -rff resultados/calibracion-pd.csv
    marca "Paso 2.1 umbral de la PD: fin, código $?"

    marca "Paso 2.2 FiltroRyP: inicio"
    "$JAVA" -Xmx4g -cp "$JAR" mx.tecnm.knaplab.bench.FiltroRyP | tee -a "$BITACORA"
    marca "Paso 2.2 FiltroRyP: fin"

    if grep -qx "DC_n100_r1000_s1" resultados/exp2-instancias-ryp.txt; then
        echo "DC_n100_r1000_s1" > resultados/calibracion-ryp.txt
    else
        head -1 resultados/exp2-instancias-ryp.txt > resultados/calibracion-ryp.txt
    fi
    apartar resultados/calibracion-ryp.csv
    # El orden de las profundidades importa: exp2.py asigna 10 filas a cada una, en este orden.
    for profundidad in 2 4 6 8 10; do
        marca "Paso 2.3 profundidad $profundidad con $P_MAX hilos: inicio"
        ryp rp-par "$P_MAX" "$profundidad" resultados/calibracion-ryp.txt resultados/calibracion-ryp.csv \
            || falla "la calibración con profundidad $profundidad terminó con error"
    done
    marca "Paso 2.3 profundidad: fin"
    "$PYTHON" analisis/exp2.py --calibracion > resultados/calibracion-elegida.txt \
        || falla "exp2.py --calibracion terminó con error"
    tee -a "$BITACORA" < resultados/calibracion-elegida.txt
}

parametro() {
    if [ ! -f resultados/calibracion-elegida.txt ]; then
        echo "Falta resultados/calibracion-elegida.txt: corre primero ./correr-exp2.sh calibracion" >&2
        exit 1
    fi
    local valor
    valor=$(grep "^$1=" resultados/calibracion-elegida.txt | cut -d= -f2 | tr -d '\r')
    if [ -z "$valor" ]; then
        echo "resultados/calibracion-elegida.txt no tiene $1: corre de nuevo ./correr-exp2.sh calibracion" >&2
        exit 1
    fi
    echo "$valor"
}

etapa_pd() {
    local umbral
    umbral=$(parametro umbral) || exit 1
    local variantes="legado,pd"
    for p in $(hilos); do
        variantes="$variantes,pd-par-$p"
    done
    marca "Paso 3 PD con JMH (umbral $umbral, variantes $variantes): inicio"
    "$JAVA" -jar "$JAR" Experimento2PD -p umbral="$umbral" -p variante="$variantes" \
        -rf csv -rff resultados/exp2-pd-jmh.csv
    local codigo=$?
    marca "Paso 3 PD con JMH: fin, código $codigo"
    [ "$(wc -l < resultados/exp2-pd-jmh.csv)" -gt 100 ] || falla "exp2-pd-jmh.csv quedó incompleto"
}

etapa_ryp() {
    local profundidad
    profundidad=$(parametro profundidad) || exit 1
    apartar resultados/exp2-ryp.csv
    marca "Paso 4 rp: inicio"
    ryp rp 1 "$profundidad" resultados/exp2-instancias-ryp.txt resultados/exp2-ryp.csv || falla "rp terminó con error"
    for p in $(hilos); do
        marca "Paso 4 rp-par $p (profundidad $profundidad): inicio"
        ryp rp-par "$p" "$profundidad" resultados/exp2-instancias-ryp.txt resultados/exp2-ryp.csv \
            || falla "rp-par con $p hilos terminó con error"
    done
    marca "Paso 4: fin"
}

etapa_analisis() {
    marca "Paso 5 análisis"
    "$PYTHON" analisis/exp2.py | tee resultados/exp2-resumen.txt
}

case "$ETAPA" in
    incumbente) etapa_incumbente ;;
    calibracion) etapa_calibracion ;;
    pd) etapa_pd ;;
    ryp) etapa_ryp ;;
    analisis) etapa_analisis ;;
    resto)
        etapa_calibracion
        etapa_pd
        etapa_ryp
        etapa_analisis
        ;;
    todo)
        etapa_incumbente
        etapa_calibracion
        etapa_pd
        etapa_ryp
        etapa_analisis
        ;;
    *)
        echo "Etapa desconocida: $ETAPA (incumbente, calibracion, pd, ryp, analisis, resto o todo)"
        exit 1
        ;;
esac
marca "Experimento 2: terminó la etapa $ETAPA"
