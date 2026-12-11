#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"
./compilar.sh > /dev/null
java -Dstdout.encoding=UTF-8 -cp out/principal listacompras.Principal
