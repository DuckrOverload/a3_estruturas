#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"
rm -rf out/teste
mkdir -p out/teste
javac -encoding UTF-8 -d out/teste $(find src teste -name "*.java")
java -Dstdout.encoding=UTF-8 -cp out/teste listacompras.TestesListaDeCompras
