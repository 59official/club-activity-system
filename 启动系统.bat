@echo off
rem ============================================
rem  社团活动报名与签到管理系统 · 一键启动
rem  关闭本窗口即停止系统
rem ============================================
title 社团活动报名签到系统 - 运行中
cls
echo.
echo      ============================================
echo        社团活动报名与签到管理系统 正在启动...
echo      ============================================
echo.
echo      启动完成后请用浏览器打开：
echo.
echo              http://127.0.0.1:8081/club
echo.
echo      演示账号：admin / leader1 / leader2 / student1~4
echo      演示密码：123456
echo.
echo      关闭本窗口即可停止系统。
echo.
echo      --------------------------------------------
echo.

set "JAVA_HOME=D:\jdk"
set "CATALINA_HOME=D:\javawebwork\apache-tomcat-9.0.123"
set "CATALINA_BASE=D:\javawebwork\apache-tomcat-9.0.123"

call "D:\javawebwork\apache-tomcat-9.0.123\bin\catalina.bat" run
