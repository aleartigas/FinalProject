@echo off
setlocal EnableDelayedExpansion
set "JAVA_HOME=C:\Program Files\Java\jdk1.8.0_161"
set "PATH=%JAVA_HOME%\bin;%PATH%"
cd /d "%~dp0"
set "root=%CD%"

if exist sources.txt del sources.txt
for /f "delims=" %%f in ('dir /s /b src\*.java') do (
  set "line=%%f"
  set "line=!line:%root%\=!"
  set "line=!line:\=/!"
  echo "!line!">>sources.txt
)

if exist bin rmdir /s /q bin
mkdir bin

javac -source 1.7 -target 1.7 -encoding UTF-8 -Xlint:-options -d bin @sources.txt
set "RC=%ERRORLEVEL%"

if exist sources.txt del sources.txt

if "%RC%"=="0" (
  echo COMPILACION OK - JDK 8
) else (
  echo ERROR DE COMPILACION: %RC%
)

endlocal & exit /b %RC%
