#!/usr/bin/env sh
# Inicia o jogo (usa o jar se existir, senao as classes compiladas).
set -eu
cd "$(dirname "$0")"

if [ -n "${JAVA_HOME:-}" ] && [ -x "$JAVA_HOME/bin/java" ]; then
    JAVA="$JAVA_HOME/bin/java"
else
    JAVA="$(command -v java || true)"
fi
if [ -z "${JAVA:-}" ]; then
    echo "ERRO: java nao encontrado. Instale um JDK/JRE 17+ e tente de novo." >&2
    exit 1
fi

if [ -f ChipForge.jar ]; then
    exec "$JAVA" -jar ChipForge.jar "$@"
elif [ -d out/classes ]; then
    exec "$JAVA" -cp out/classes chipforge.Main "$@"
else
    echo "Nada compilado ainda. Rode ./build.sh primeiro." >&2
    exit 1
fi
