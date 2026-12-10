@echo off
setlocal
rem ---------------------------------------------------------------
rem  RepartoPanadero - lanzador para Windows
rem  Requiere: Java 26 + (MySQL con la base de datos 'uclm' cargada)
rem
rem  Seleccion de Java (en este orden):
rem    1) %JAVA_HOME%\bin\java.exe
rem    2) JDK integrado de Apache NetBeans  ("%ProgramFiles%\Apache NetBeans\jdk")
rem    3) 'java' del PATH
rem ---------------------------------------------------------------
chcp 65001 >nul 2>&1

set "JAVACMD="

if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "JAVACMD=%JAVA_HOME%\bin\java.exe"

if not defined JAVACMD if exist "%ProgramFiles%\Apache NetBeans\jdk\bin\java.exe" set "JAVACMD=%ProgramFiles%\Apache NetBeans\jdk\bin\java.exe"

if not defined JAVACMD if exist "%ProgramFiles(x86)%\Apache NetBeans\jdk\bin\java.exe" set "JAVACMD=%ProgramFiles(x86)%\Apache NetBeans\jdk\bin\java.exe"

if not defined JAVACMD set "JAVACMD=java"

rem --- comprobar que es Java 26 o superior ---
set "JAVAMAJOR="
for /f "tokens=3" %%a in ('"%JAVACMD%" -version 2^>^&1') do if not defined JAVAMAJOR set "JAVAMAJOR=%%a"
set "JAVAMAJOR=%JAVAMAJOR:"=%"
for /f "tokens=1 delims=." %%a in ("%JAVAMAJOR%") do set "JAVAMAJOR=%%a"

echo Java: %JAVACMD%
echo Version Java major: %JAVAMAJOR%

if not defined JAVAMAJOR goto versionBad
if %JAVAMAJOR% LSS 26 goto versionBad

"%JAVACMD%" -Dstdout.encoding=UTF-8 -Dfile.encoding=UTF-8 -jar "%~dp0dist\RepartoPanadero.jar" %*
set "RC=%ERRORLEVEL%"
pause
endlocal & exit /b %RC%

:versionBad
echo.
echo [ERROR] Se requiere Java 26 o superior.
echo   - Instala JDK 26, o
echo   - apunta JAVA_HOME a un JDK 26, p. ej.  set JAVA_HOME=C:\Program Files\Apache NetBeans\jdk , o
echo   - ejecuta con el java de JDK 26 en el PATH.
echo.
echo Java detectado: %JAVACMD%
"%JAVACMD%" -version
echo.
pause
endlocal & exit /b 1
