@echo off
rem Compile MiniNet puis lance le serveur sur http://localhost:8080
rem Prerequis : Java 21 et Maven
chcp 65001 > nul
cd /d "%~dp0"
call mvn -q package || exit /b 1
java -jar target\mininet.jar %1
