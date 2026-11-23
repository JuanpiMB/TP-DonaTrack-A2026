@echo off
rem DonaTrack adapter: local engine only, no automatic downloads or hooks.
node "%~dp0..\..\..\tooling\impeccable.mjs" %*
exit /b %errorlevel%
