#!/bin/bash
# Сборка: классы в out/, исполняемый JAR в корне проекта
set -e
cd "$(dirname "$0")"
rm -rf out
mkdir -p out
javac --release 11 -encoding UTF-8 -d out src/*.java
jar --create --file kuznyechik-encryptor.jar --main-class Main -C out .
echo "Готово: java -jar kuznyechik-encryptor.jar"
