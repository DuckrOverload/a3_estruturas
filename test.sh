#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"
rm -rf out/test
mkdir -p out/test
javac -encoding UTF-8 -d out/test $(find src test -name "*.java")
java -Dstdout.encoding=UTF-8 -cp out/test shoppinglist.ShoppingListTests
