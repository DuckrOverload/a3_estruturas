@echo off
cd /d "%~dp0"
chcp 65001 > nul
if exist out\test rmdir /s /q out\test
mkdir out\test
dir /s /b src\*.java test\*.java > out\fontes-test.txt
javac -encoding UTF-8 -d out\test @out\fontes-test.txt
java -Dstdout.encoding=UTF-8 -cp out\test shoppinglist.ShoppingListTests
