@echo off
chcp 65001 >nul
setlocal
set "MYSQLD=C:\Program Files\MySQL\MySQL Server 9.7\bin\mysqld.exe"
set "BASE=C:\Program Files\MySQL\MySQL Server 9.7"
set "DATA=D:\vocabcheckin-mysql-data"
if not exist "%MYSQLD%" (
  echo [ERROR] MySQL 9.7 not found, please edit MYSQLD path in this script.
  exit /b 1
)
if not exist "%DATA%\ibdata1" (
  "%MYSQLD%" --no-defaults --initialize-insecure --basedir="%BASE%" --datadir="%DATA%"
)
echo [INFO] Starting local MySQL on port 3307 (root, empty password)...
start "vocab-mysql" /B "%MYSQLD%" --no-defaults --basedir="%BASE%" --datadir="%DATA%" --port=3307 --mysqlx=0 --character-set-server=utf8mb4 --collation-server=utf8mb4_general_ci
endlocal
