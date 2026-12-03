@echo off
rem Starts the Clyq hub on port 5050. Pass a port to override: run-server.bat 6000
java -cp bin com.clyq.net.ClyqServer %1
