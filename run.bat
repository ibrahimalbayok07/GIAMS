@echo off
rem Compiles and starts GIAMS. Add --console after run.bat for the text menu.
rem If "javac" is not in PATH, this script looks for an installed JDK automatically.
cd /d "%~dp0"

where javac >nul 2>nul
if not errorlevel 1 goto compile

set "GIAMS_JDK="
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" set "GIAMS_JDK=%JAVA_HOME%\bin"
if defined GIAMS_JDK goto usejdk

for /d %%D in ("C:\Program Files\Java\jdk*" "C:\Program Files\Eclipse Adoptium\jdk*" "C:\Program Files\Microsoft\jdk*" "C:\Program Files\Zulu\zulu*") do if exist "%%~D\bin\javac.exe" set "GIAMS_JDK=%%~D\bin"
if defined GIAMS_JDK goto usejdk

echo.
echo Could not find the JDK. Install a JDK (Java 8 or newer) or add its "bin" folder to PATH.
pause
exit /b 1

:usejdk
echo Using JDK found in: %GIAMS_JDK%
set "PATH=%GIAMS_JDK%;%PATH%"

:compile
if not exist out mkdir out
javac -encoding UTF-8 -d out src\giams\*.java src\giams\model\*.java src\giams\exceptions\*.java src\giams\system\*.java src\giams\console\*.java src\giams\gui\*.java
if errorlevel 1 (
    echo.
    echo Compilation failed - see the message above.
    pause
    exit /b 1
)
java -cp out giams.GIAMS %*
if errorlevel 1 pause
