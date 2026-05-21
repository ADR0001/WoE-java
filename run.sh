#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"
mkdir -p out
find src/main/java -name "*.java" > out/sources.txt
javac -encoding UTF-8 -source 8 -target 8 -d out @out/sources.txt
java -cp out org.centrale.objet.woe.ui.SwingMain
