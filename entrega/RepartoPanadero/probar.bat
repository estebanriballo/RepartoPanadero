@echo off
setlocal
rem ---------------------------------------------------------------
rem  RepartoPanadero - prueba scripted del menú (smoke test)
rem  No requiere preparar nada más que la base de datos 'uclm' cargada.
rem  La entrada test\entrada-probar.txt se REGISTRA 'maria'/'clave123'
rem  rol 'cliente', autentica y realiza un pedido PAN-BARRA.
rem ---------------------------------------------------------------
chcp 65001 >nul 2>&1

set "JAVACMD="

if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "JAVACMD=%JAVA_HOME%\bin\java.exe"
if not defined JAVACMD if exist "%ProgramFiles%\Apache NetBeans\jdk\bin\java.exe" set "JAVACMD=%ProgramFiles%\Apache NetBeans\jdk\bin\java.exe"
if not defined JAVACMD if exist "%ProgramFiles(x86)%\Apache NetBeans\jdk\bin\java.exe" set "JAVACMD=%ProgramFiles(x86)%\Apache NetBeans\jdk\bin\java.exe"
if not defined JAVACMD set "JAVACMD=java"

set "JAVAMAJOR="
for /f "tokens=3" %%a in ('"%JAVACMD%" -version 2^>^&1') do if not defined JAVAMAJOR set "JAVAMAJOR=%%a"
set "JAVAMAJOR=%JAVAMAJOR:"=%"
for /f "tokens=1 delims=." %%a in ("%JAVAMAJOR%") do set "JAVAMAJOR=%%a"

echo Java: %JAVACMD%
echo Version Java major: %JAVAMAJOR%

if not defined JAVAMAJOR goto versionBad
if %JAVAMAJOR% LSS 26 goto versionBad

set "ENTRADA=%~dp0test\entrada-probar.txt"
echo Entrada scripted: %ENTRADA%
if not exist "%ENTRADA%" goto noEntrada

"%JAVACMD%" -Dstdout.encoding=UTF-8 -Dfile.encoding=UTF-8 -jar "%~dp0dist\RepartoPanadero.jar" < "%ENTRADA%"
set "RC=%ERRORLEVEL%"
echo.
echo (salida terminada; codigo=%RC%)
pause
endlocal & exit /b %RC%

:versionBad
echo.
echo [ERROR] Se requiere Java 26 o superior. Java detectado: %JAVACMD%
"%JAVACMD%" -version
echo.
echo  - apunta JAVA_HOME a un JDK 26, p. ej.  set JAVA_HOME=C:\Program Files\Apache NetBeans\jdk
pause
endlocal & exit /b 1

:noEntrada
echo.
echo [ERROR] No se encuentra el fichero de entrada: %ENTRADA%
echo  (Debe existir test\entrada-probar.txt dentro del paquete.)
pause
endlocal & exit /b 1
