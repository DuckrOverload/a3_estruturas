#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"
rm -rf out/principal
mkdir -p out/principal
javac -encoding UTF-8 -d out/principal $(find src -name "*.java")
echo "Compilação concluída em out/principal"
