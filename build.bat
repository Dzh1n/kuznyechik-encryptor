@echo off
rem Сборка: классы в out\, исполняемый JAR в корне проекта
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
javac --release 11 -encoding UTF-8 -d out src\*.java
if errorlevel 1 exit /b 1
jar --create --file kuznyechik-encryptor.jar --main-class Main -C out .
if errorlevel 1 exit /b 1
echo Готово: java -jar kuznyechik-encryptor.jar
