@echo off
setlocal
cd /d "%~dp0"

set "JAR_PATH=%~dp0TPVBar-1.0.jar"
set "JAVA_EXE="

if not exist "%JAR_PATH%" (
    echo No se encuentra el archivo:
    echo %JAR_PATH%
    goto error
)

for /d %%D in ("%ProgramFiles%\Java\jdk-25*") do (
    if exist "%%~fD\bin\javaw.exe" set "JAVA_EXE=%%~fD\bin\javaw.exe"
)

if not defined JAVA_EXE if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javaw.exe" (
    set "JAVA_EXE=%JAVA_HOME%\bin\javaw.exe"
)

if not defined JAVA_EXE for /f "delims=" %%J in ('where javaw 2^>nul') do (
    if not defined JAVA_EXE set "JAVA_EXE=%%J"
)

if not defined JAVA_EXE (
    echo No se encontro javaw.exe. Instala Java 25 o superior y vuelve a intentarlo.
    goto error
)

start "" /b "%JAVA_EXE%" -jar "%JAR_PATH%" > "%TEMP%\TPVBar.log" 2>&1
if errorlevel 1 (
    echo No se pudo iniciar TPVBar. Comprueba el registro: %TEMP%\TPVBar.log
    goto error
)
exit /b 0

:error
echo.
pause
exit /b 1