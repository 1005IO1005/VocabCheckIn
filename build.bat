@echo off
chcp 65001 >nul
setlocal
set "JDK=D:\JetBrains\IntelliJ IDEA 2026.2.1\jbr"
if not exist "%JDK%\bin\javac.exe" set "JDK=%JAVA_HOME%"
if not exist "%JDK%\bin\javac.exe" (
  echo [ERROR] javac.exe not found. Set JAVA_HOME or edit JDK path in this script.
  exit /b 1
)
if not exist build mkdir build
"%JDK%\bin\javac.exe" -encoding UTF-8 -Xlint:all -sourcepath src -cp "lib\*" -d build src\com\vocabcheckin\Main.java
if errorlevel 1 (
  echo [ERROR] Build failed.
  exit /b 1
)
echo [OK] Build succeeded, output in build\
endlocal
