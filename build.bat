@echo off
cd /d "%~dp0"
if exist out\principal rmdir /s /q out\principal
mkdir out\principal
dir /s /b src\*.java > out\fontes.txt
javac -encoding UTF-8 -d out\principal @out\fontes.txt
echo Compilacao concluida em out\principal
