@echo off
setlocal
cd /d "%~dp0"
if "%FLYGAME_DB_PASSWORD%"=="" (
  set /p FLYGAME_DB_PASSWORD=MySQL password:
)
java -jar target\fly-game-springboot.jar
endlocal
