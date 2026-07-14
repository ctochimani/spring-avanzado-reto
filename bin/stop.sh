#!/bin/bash

DIR_PROYECTO="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$DIR_PROYECTO"

PID_FILE="facturacion.pid"

if [ ! -f "$PID_FILE" ]; then
    echo "No se encontró $PID_FILE. ¿El servicio está corriendo?"
    exit 1
fi

PID=$(cat "$PID_FILE")

if kill -0 "$PID" 2>/dev/null; then
    echo "Deteniendo facturacion (PID $PID)..."
    kill "$PID"
    rm "$PID_FILE"
    echo "Servicio detenido."
else
    echo "El proceso $PID ya no existe. Limpiando $PID_FILE."
    rm "$PID_FILE"
fi