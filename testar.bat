@echo off
cd /d "%~dp0"
chcp 65001 > nul
if exist out\teste rmdir /s /q out\teste
mkdir out\teste
dir /s /b src\*.java teste\*.java > out\fontes-teste.txt
javac -encoding UTF-8 -d out\teste @out\fontes-teste.txt
java -Dstdout.encoding=UTF-8 -cp out\teste listacompras.TestesListaDeCompras
