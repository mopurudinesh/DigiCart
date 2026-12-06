@echo off
powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File "%~dp0migrate-database.ps1"
