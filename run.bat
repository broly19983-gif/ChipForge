@echo off
REM Inicia o ChipForge (Windows).
setlocal
cd /d "%~dp0"

if exist ChipForge.jar (
  java -jar ChipForge.jar %*
) else if exist out\classes (
  java -cp out\classes chipforge.Main %*
) else (
  echo Nada compilado ainda. Rode build.bat primeiro.
  exit /b 1
)
endlocal
