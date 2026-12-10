@echo off
cd /d "%~dp0"
if exist out-test rmdir /s /q out-test
dir /s /b src\*.java test\*.java > sources.txt
javac --release 17 -encoding UTF-8 -d out-test @sources.txt
if errorlevel 1 goto :end
del sources.txt
java -cp out-test LogicTests
:end
