@echo off
cd /d "%~dp0"
chcp 65001 > nul
call compilar.bat > nul
java -Dstdout.encoding=UTF-8 -Dstdin.encoding=UTF-8 -cp out\principal listacompras.Principal
