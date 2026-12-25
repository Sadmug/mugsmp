@echo off
cd /d "%~dp0.."
where pythonw >nul 2>nul || (echo Python est introuvable. Installe-le depuis python.org, en cochant "Add to PATH". & pause & exit /b 1)
start "" pythonw "%~dp0gestion_serveur.py"
