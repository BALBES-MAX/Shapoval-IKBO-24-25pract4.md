@echo off
setlocal
cd /d "%~dp0"
set "JAVAC=javac"
set "JAVA=java"
if defined JAVA_HOME set "JAVAC=%JAVA_HOME%\bin\javac.exe"
if defined JAVA_HOME set "JAVA=%JAVA_HOME%\bin\java.exe"
if not exist build mkdir build
"%JAVAC%" --release 17 -encoding UTF-8 -d build src\*.java tests\*.java
if errorlevel 1 exit /b 1
if /i "%~1"=="build" exit /b 0
if /i "%~1"=="test" goto test
if /i "%~1"=="assemble" goto assemble
echo Usage: run.bat build ^| test ^| assemble ^<source.csv^> ^<output.bin^> [--test^|--fields]
exit /b 1
:test
"%JAVA%" -cp build AssemblerTest
exit /b %errorlevel%
:assemble
"%JAVA%" -cp build Assembler %2 %3 %4
exit /b %errorlevel%
