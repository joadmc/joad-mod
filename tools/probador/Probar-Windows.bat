@echo off
chcp 65001 >nul
title Probador de Joad Cosmetics
cd /d "%~dp0"
set "UV_DIR=%~dp0.uv"
set "UV_CACHE_DIR=%UV_DIR%\cache"
set "UV_PYTHON_INSTALL_DIR=%UV_DIR%\python"
if not exist "%UV_DIR%\uv.exe" (
  echo Preparando el probador por primera vez ^(descarga uv de GitHub astral-sh^)...
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; New-Item -ItemType Directory -Force '%UV_DIR%' | Out-Null; Invoke-WebRequest 'https://github.com/astral-sh/uv/releases/latest/download/uv-x86_64-pc-windows-msvc.zip' -OutFile '%UV_DIR%\uv.zip'; Expand-Archive -Force '%UV_DIR%\uv.zip' '%UV_DIR%'"
  if errorlevel 1 (
    echo No pude descargar uv. Revisa tu internet y vuelve a darle doble clic.
    pause
    exit /b 1
  )
)
"%UV_DIR%\uv.exe" run --no-project --python 3.12 --with portablemc==5.0.6 "%~dp0probador.py" %*
echo.
pause
