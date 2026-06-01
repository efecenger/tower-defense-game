@echo off
if exist out rmdir /s /q out
mkdir out
javac -encoding UTF-8 -d out src\termProject\*.java
if errorlevel 1 exit /b 1
xcopy /E /I /Y resources\* out\ >nul
java -cp out termProject.Main
