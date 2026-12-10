#!/bin/sh
# ---------------------------------------------------------------
# RepartoPanadero - prueba scripted del menú (smoke test)
# No requiere preparar nada más que la base de datos 'uclm' cargada.
# test/entrada-probar.txt se REGISTRA 'maria'/'clave123' rol 'cliente',
# autentica y realiza un pedido PAN-BARRA.
# ---------------------------------------------------------------
DIR=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)

JAVACMD=""
if [ -n "$JAVA_HOME" ] && [ -x "$JAVA_HOME/bin/java" ]; then
    JAVACMD="$JAVA_HOME/bin/java"
fi
if [ -z "$JAVACMD" ]; then JAVACMD="java"; fi

MAJOR=$("$JAVACMD" -version 2>&1 | head -n 1 | sed -n 's/.*version "\([0-9][0-9]*\).*/\1/p')
if [ -z "$MAJOR" ]; then MAJOR=0; fi

if [ "$MAJOR" -lt 26 ]; then
    echo "[ERROR] Se requiere Java 26 o superior. Java detectado: $JAVACMD"
    "$JAVACMD" -version
    exit 1
fi

"$JAVACMD" -Dstdout.encoding=UTF-8 -Dfile.encoding=UTF-8 -jar "$DIR/dist/RepartoPanadero.jar" < "$DIR/test/entrada-probar.txt"
