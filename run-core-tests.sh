#!/bin/sh
# Compila o núcleo (sem Minecraft) para Java 8 e roda os testes.
set -e
rm -rf build/coretests && mkdir -p build/coretests
B=src/main/java/com/anticheatdetector
FILES=$(find $B/analysis $B/tracking $B/detectors $B/core/AsyncAnalyzer.java $B/config/Config.java $B/network/NetworkMonitor.java test -name '*.java')
if command -v javac >/dev/null 2>&1; then JC=javac; else JC="java -m jdk.compiler/com.sun.tools.javac.Main"; fi
$JC --release 8 -nowarn -encoding UTF-8 -d build/coretests $FILES 2>/dev/null || $JC -source 8 -target 8 -encoding UTF-8 -d build/coretests $FILES
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp build/coretests CoreTests
