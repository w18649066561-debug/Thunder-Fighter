@echo off
setlocal
cd /d "%~dp0"
if "%MYSQL_HOME%"=="" (
  echo MYSQL_HOME is not set.
  exit /b 1
)
if "%FLYGAME_DB_PASSWORD%"=="" (
  set /p FLYGAME_DB_PASSWORD=MySQL password:
)
set MYSQL_PWD=%FLYGAME_DB_PASSWORD%
"%MYSQL_HOME%\bin\mysql.exe" -uroot --default-character-set=utf8mb4 < sql\init.sql
set MYSQL_PWD=
endlocal
