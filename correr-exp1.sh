#!/usr/bin/env bash
# Corre todo el Experimento 1 (unas 5 horas). Desde la raíz del repositorio, con Git Bash o Linux:
#   mvn -DskipTests package
#   ./correr-exp1.sh
# La máquina debe estar conectada a la corriente, sin suspensión y sin otros programas abiertos.
set -u

JAVA="java"
if [ -n "${JAVA_HOME:-}" ]; then
    JAVA="$JAVA_HOME/bin/java"
fi

if ! "$JAVA" -version 2>&1 | head -1 | grep -q '"21\.'; then
    echo "Se requiere Java 21; se encontró:"
    "$JAVA" -version
    exit 1
fi

JAR=knaplab-bench/target/benchmarks.jar
if [ ! -f "$JAR" ]; then
    echo "No existe $JAR; primero ejecuta: mvn -DskipTests package"
    exit 1
fi

mkdir -p resultados
BITACORA=resultados/bitacora-exp1.txt
: > "$BITACORA"

correr() {
    local id="$1"
    shift
    echo "=== $id: inicio $(date '+%Y-%m-%d %H:%M:%S')" | tee -a "$BITACORA"
    "$JAVA" -jar "$JAR" "$@"
    local codigo=$?
    echo "=== $id: fin $(date '+%Y-%m-%d %H:%M:%S'), código de salida $codigo" | tee -a "$BITACORA"
}

correr E1a Experimento1A -prof gc -rf csv -rff resultados/exp1-E1a.csv
correr E1b Experimento1B -rf csv -rff resultados/exp1-E1b.csv
correr E1c Experimento1C -rf csv -rff resultados/exp1-E1c.csv
correr E1d Experimento1A -jvmArgsAppend -XX:-Inline -rf csv -rff resultados/exp1-E1d.csv

echo "Experimento 1 terminado. Revisa $BITACORA"
