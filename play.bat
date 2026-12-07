@echo off
setlocal

set "CURRENT_DIR=%CD%"
for %%I in (.) do set "EXPECTED_DIR=%%~nxI"

echo %EXPECTED_DIR%

if /i "%EXPECTED_DIR%"=="Breakout" (
    echo Breakout installation directory found.

    if exist "%CURRENT_DIR%\target\" (
        echo Maven build directory found.

        if exist "%CURRENT_DIR%\target\Breakout-1.0-SNAPSHOT.jar" (
            echo Game found, launching game...
            java -jar "%CURRENT_DIR%\target\Breakout-1.0-SNAPSHOT.jar"
        ) else (
            echo Java JAR file missing, please compile the project using: mvn clean package
            exit /b 1
        )
    ) else (
        echo Maven build folder does not exist, please compile the project using: mvn clean package
        exit /b 1
    )
) else (
    echo Please run the script from the Breakout installation directory.
    exit /b 1
)

endlocal
