#!/bin/bash

# Nos posicionamos en la raíz del proyecto, sin importar desde dónde se llame el script
DIR_PROYECTO="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$DIR_PROYECTO"

JAR="target/facturacion-0.0.1-SNAPSHOT.jar"
LOG="facturacion.log"
PID_FILE="facturacion.pid"

if [ -f "$PID_FILE" ] && kill -0 "$(cat "$PID_FILE")" 2>/dev/null; then
    echo "El servicio ya está corriendo (PID $(cat "$PID_FILE"))."
    exit 1
fi

echo "Iniciando facturacion..."
nohup java -jar "$JAR" > "$LOG" 2>&1 &
echo $! > "$PID_FILE"
echo "Servicio iniciado con PID $(cat "$PID_FILE"). Log en $LOG"