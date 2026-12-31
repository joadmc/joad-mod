#!/usr/bin/env bash
# Probador de Joad Cosmetics (Linux). Doble clic → "Ejecutar en terminal", o: ./probar-linux.sh
cd "$(dirname "$0")"
UV_DIR="$PWD/.uv"
export UV_CACHE_DIR="$UV_DIR/cache" UV_PYTHON_INSTALL_DIR="$UV_DIR/python"
if [ ! -x "$UV_DIR/uv" ]; then
  echo "Preparando el probador por primera vez (descarga uv de GitHub astral-sh)..."
  mkdir -p "$UV_DIR"
  curl -fsSL https://github.com/astral-sh/uv/releases/latest/download/uv-x86_64-unknown-linux-gnu.tar.gz | tar -xz -C "$UV_DIR" --strip-components=1 \
    || { echo "No pude descargar uv. Revisa tu internet."; read -r -p "Enter para cerrar"; exit 1; }
fi
"$UV_DIR/uv" run --no-project --python 3.12 --with portablemc==5.0.6 ./probador.py "$@"
read -r -p "Enter para cerrar"
