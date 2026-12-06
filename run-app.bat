@echo off
cd /d "%~dp0"
if not exist target\vitacore-klinik-desktop-5.18.0.jar (
  echo Calistirilabilir paket bulunamadi. IntelliJ IDEA'da pom.xml dosyasini acip Maven Lifecycle ^> package calistirin.
  pause
  exit /b 1
)
java -jar target\vitacore-klinik-desktop-5.18.0.jar
