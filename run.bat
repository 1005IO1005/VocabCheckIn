@echo off
chcp 65001 >nul
setlocal
call "%~dp0build.bat" || exit /b 1
set "JDK=D:\JetBrains\IntelliJ IDEA 2026.2.1\jbr"
if not exist "%JDK%\bin\java.exe" set "JDK=%JAVA_HOME%"
"%JDK%\bin\java.exe" -Dfile.encoding=UTF-8 -cp "build;lib\*" com.vocabcheckin.Main %*
endlocal
