@echo off
REM ============================================================
REM  Clue-Based Safe Unlock – build and run script (Windows)
REM ============================================================
REM  Requirements: JDK 17 or later on your PATH.
REM  Usage:   build_run.bat          (compile + run)
REM           build_run.bat test     (compile + run tests only)
REM ============================================================

setlocal

set SRC_DIR=src
set OUT_DIR=out
set MAIN_CLASS=safe.Main
set TEST_CLASS=safe.tests.SafeTests

REM -- Collect all .java files --
for /R %SRC_DIR% %%f in (*.java) do (
    echo %%f >> _sources.txt
)

REM -- Compile --
echo Compiling...
javac --release 17 -d %OUT_DIR% @_sources.txt
if errorlevel 1 (
    echo.
    echo BUILD FAILED. Check the errors above.
    del /Q _sources.txt 2>nul
    exit /b 1
)
del /Q _sources.txt 2>nul
echo Build successful.

REM -- Run --
if "%1"=="test" (
    echo.
    echo Running tests...
    java -cp %OUT_DIR% %TEST_CLASS%
) else (
    echo.
    echo Launching game...
    java -cp %OUT_DIR% %MAIN_CLASS%
)

endlocal
