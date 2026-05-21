@echo off
setlocal
cd /d "%~dp0"

if not exist out mkdir out
dir /s /b src\main\java\*.java > out\sources.txt
javac -encoding UTF-8 -source 8 -target 8 -d out @out\sources.txt
java -cp out org.centrale.objet.woe.ui.SwingMain

