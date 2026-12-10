@echo off
REM ---------------------------------------------------------------------
REM  Compiles and runs the project on Windows.
REM
REM  Usage:  run.bat              runs the application (main.App)
REM          run.bat Main         runs the console test of BankService
REM          run.bat ModelDemo    runs the console test of the model classes
REM
REM  Which Java is used: JAVA_HOME if it is set, otherwise an Eclipse Temurin
REM  JDK found in the usual install folders, otherwise whatever is on PATH.
REM ---------------------------------------------------------------------
setlocal
cd /d "%~dp0"

set "CLASSNAME=%1"
if "%CLASSNAME%"=="" set "CLASSNAME=App"

set "BIN="
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" set "BIN=%JAVA_HOME%\bin\"
if not defined BIN for /d %%D in ("%LOCALAPPDATA%\Programs\Eclipse Adoptium\jdk-*") do set "BIN=%%D\bin\"
if not defined BIN for /d %%D in ("%ProgramFiles%\Eclipse Adoptium\jdk-*") do set "BIN=%%D\bin\"

"%BIN%javac.exe" -d bin -sourcepath src src\main\%CLASSNAME%.java
if errorlevel 1 exit /b 1
"%BIN%java.exe" -cp bin main.%CLASSNAME%
