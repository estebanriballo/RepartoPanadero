#!/bin/sh
# ---------------------------------------------------------------
# RepartoPanadero - lanzador para Linux/macOS
# Requiere: Java 26 + (MySQL con la base de datos 'uclm' cargada)
#
# Seleccion de Java (en este orden): $JAVA_HOME, 'java' del PATH
# ---------------------------------------------------------------
DIR=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)

JAVACMD=""
if [ -n "$JAVA_HOME" ] && [ -x "$JAVA_HOME/bin/java" ]; then
    JAVACMD="$JAVA_HOME/bin/java"
fi
if [ -z "$JAVACMD" ]; then
    # JDK integrado de Apache NetBeans si existe
    for p in /opt/apache-netbeans/jdk "$HOME"/apache-netbeans/jdk /opt/netbeans/jdk; do
        if [ -x "$p/bin/java" ]; then JAVACMD="$p/bin/java"; break; fi
    done
fi
if [ -z "$JAVACMD" ]; then
    JAVACMD="java"
fi

# --- comprobar Java 26+ ---
VERLINE=$("$JAVACMD" -version 2>&1 | head -n 1)
MAJOR=$(printf '%s\n' "$VERLINE" | sed -n 's/.*version "\([0-9][0-9]*\).*/\1/p')
if [ -z "$MAJOR" ]; then MAJOR=0; fi
# Java 8 reporta version "1.8.0..." -> major real 1
if [ "$MAJOR" = "1" ]; then MAJOR=1; fi

echo "Java: $JAVACMD"
echo "Version Java major: $MAJOR"

if [ "$MAJOR" -lt 26 ]; then
    echo
    echo "[ERROR] Se requiere Java 26 o superior."
    echo "  - Instala JDK 26, o"
    echo "  - exporta JAVA_HOME=/ruta/a/jdk-26, o"
    echo "  - pon java de JDK 26 en el PATH."
    echo
    echo "Java detectado: $JAVACMD"
    "$JAVACMD" -version
    exit 1
fi

exec "$JAVACMD" -Dstdout.encoding=UTF-8 -Dfile.encoding=UTF-8 -jar "$DIR/dist/RepartoPanadero.jar" "$@"
