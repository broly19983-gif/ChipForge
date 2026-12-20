@echo off
REM Compila o ChipForge e gera ChipForge.jar (Windows).
setlocal
cd /d "%~dp0"

where javac >nul 2>nul
if errorlevel 1 (
  echo ERRO: javac nao encontrado. Instale um JDK 17+ ^(https://adoptium.net^).
  exit /b 1
)

if exist out\classes rmdir /s /q out\classes
mkdir out\classes
dir /s /b src\main\java\*.java > out\sources.txt

echo ==^> compilando
javac -encoding UTF-8 -d out\classes @out\sources.txt
if errorlevel 1 exit /b 1

echo ==^> empacotando ChipForge.jar
if exist ChipForge.jar del ChipForge.jar
jar --create --file ChipForge.jar --main-class chipforge.Main -C out\classes . -C assets assets
if errorlevel 1 exit /b 1

echo Pronto! Rode run.bat para jogar.
endlocal
