#!/bin/sh
# Partie 3 – Lance les tests JUnit 5 de la version séquentielle (partie 1).
# À lancer depuis la racine du dépôt, APRÈS la compilation (classes dans build/classes).
# Code de retour : 0 si tous les tests passent, 1 sinon -> le pipeline Jenkins s'arrête.
set -e

JUNIT_JAR=${JUNIT_JAR:-/usr/share/java/junit-platform-console-standalone.jar}

mkdir -p build/test-classes build/test-results

# 1) compiler les classes de test (elles utilisent les classes du projet et JUnit)
javac -encoding UTF-8 -d build/test-classes -cp "build/classes:$JUNIT_JAR" test/*.java

# 2) lancer tous les tests ; le rapport XML est lu par Jenkins (étape junit)
java -jar "$JUNIT_JAR" \
     --class-path "build/classes:build/test-classes" \
     --scan-class-path \
     --reports-dir build/test-results \
     --disable-banner
