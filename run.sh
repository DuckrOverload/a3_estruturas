#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"
./build.sh > /dev/null
java -Dstdout.encoding=UTF-8 -cp out/main shoppinglist.Main
