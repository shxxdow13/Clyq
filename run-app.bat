@echo off
rem Launches the Clyq app. Pass a hub to join: run-app.bat --server 192.168.1.20:5050
java -cp bin com.clyq.gui.MainFrame %*
