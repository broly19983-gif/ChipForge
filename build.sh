#!/usr/bin/env sh
# Compila o ChipForge e gera ChipForge.jar na raiz do projeto.
# Requer um JDK 17+ (javac e jar no PATH, ou JAVA_HOME definido).
set -eu
cd "$(dirname "$0")"

if [ -n "${JAVA_HOME:-}" ] && [ -x "$JAVA_HOME/bin/javac" ]; then
    JAVAC="$JAVA_HOME/bin/javac"
    JAR="$JAVA_HOME/bin/jar"
else
    JAVAC="$(command -v javac || true)"
    JAR="$(command -v jar || true)"
fi

if [ -z "${JAVAC:-}" ] || [ -z "${JAR:-}" ]; then
    echo "ERRO: javac/jar nao encontrados." >&2
    echo "Instale um JDK 17 ou superior (https://adoptium.net) e rode de novo." >&2
    exit 1
fi

echo "==> compilando com $JAVAC"
rm -rf out/classes
mkdir -p out/classes
find src/main/java -name '*.java' > out/sources.txt
"$JAVAC" -encoding UTF-8 -d out/classes @out/sources.txt

echo "==> empacotando ChipForge.jar"
rm -f ChipForge.jar
"$JAR" --create --file ChipForge.jar --main-class chipforge.Main \
    -C out/classes . -C assets assets

echo "Pronto! Rode com: ./run.sh   (ou java -jar ChipForge.jar)"
