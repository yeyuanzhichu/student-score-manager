@echo off
chcp 65001 >nul
setlocal
set "CATALINA_HOME=D:\apache-tomcat-9.0.124"
if not exist "%CATALINA_HOME%\bin\shutdown.bat" (
  echo 未找到 Tomcat9：%CATALINA_HOME%
  echo 请修改本文件的 CATALINA_HOME。
  pause
  exit /b 1
)
call "%CATALINA_HOME%\bin\shutdown.bat"
echo 已发送停止指令。
pause
endlocal
