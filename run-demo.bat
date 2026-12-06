@echo off
setlocal
cd /d "%~dp0"
if not exist build\classes mkdir build\classes
dir /s /b src\main\java\*.java > build\sources.txt
javac --release 17 -encoding UTF-8 -d build\classes @build\sources.txt
if errorlevel 1 (
  echo Derleme basarisiz. JDK 17 veya uzeri kurulu oldugunu kontrol edin.
  pause
  exit /b 1
)
echo VitaCore Klinik 5.18 masaustu onizlemesi aciliyor...
java -cp "build\classes;." vitacore.Main --preview
endlocal
