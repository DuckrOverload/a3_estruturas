#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"
rm -rf out/main
mkdir -p out/main
javac -encoding UTF-8 -d out/main $(find src -name "*.java")
echo "Compilação concluída em out/main"
