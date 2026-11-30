#!/bin/sh
# Compile MiniNet puis lance le serveur sur http://localhost:8080
# Prérequis : Java 21 et Maven
cd "$(dirname "$0")" || exit 1
mvn -q package || exit 1
java -jar target/mininet.jar "${1:-8080}"
