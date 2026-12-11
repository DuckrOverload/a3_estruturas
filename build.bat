@echo off
cd /d "%~dp0"
if exist out\main rmdir /s /q out\main
mkdir out\main
dir /s /b src\*.java > out\fontes.txt
javac -encoding UTF-8 -d out\main @out\fontes.txt
echo Compilacao concluida em out\main
