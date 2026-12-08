@echo off
setlocal

:: Installation variables
set "REPO_URL=https://github.com/GBaath/Breakout.git"

echo.
echo *************************
echo * Breakout Installation *
echo *************************

:: Dependency checks
echo.
echo Checking Dependencies...

:: Check that Git is installed
where git >nul 2>&1
if errorlevel 1 (
    echo Git is not installed, please install Git.
    exit /b 1
)
for /f "tokens=3" %%i in ('git --version') do set "GIT_VERSION=%%i"
echo Git version %GIT_VERSION% installed.

:: Check that Java is installed and has the correct version
where java >nul 2>&1
if errorlevel 1 (
    echo Java is not installed, please install Java JDK 25.
    exit /b 1
)
for /f "tokens=2" %%i in ('java --version 2^>^&1') do (
    set "JAVA_VERSION=%%i"
    goto :check_java_version
)
:check_java_version
echo Java version %JAVA_VERSION% installed.

for /f "tokens=1 delims=." %%a in ("%JAVA_VERSION%") do set "JAVA_MAJOR=%%a"
if not "%JAVA_MAJOR%"=="25" (
    echo Java 25 required, please install Java JDK 25.
    exit /b 1
)

:: Download remote repo
echo.
echo Downloading and Compiling Game...
git clone "%REPO_URL%"
if errorlevel 1 exit /b 1

cd Breakout || exit /b 1

call mvnw.cmd clean package
if errorlevel 1 exit /b 1

echo.
echo ***************************
echo * Installation Successful *
echo ***************************
echo.
echo Run play.bat script in the Breakout directory to play the game!

endlocal
