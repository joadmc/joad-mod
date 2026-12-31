#!/usr/bin/env bash
# Probador de Joad Cosmetics (Linux: Linux Mint, Ubuntu...).
# Doble clic → "Ejecutar en terminal" (o "Ejecutar"), o en una terminal: ./probar-linux.sh
cd "$(dirname "$(readlink -f "$0")")" || exit 1

# Si se abrió sin terminal (doble clic → "Ejecutar"), se vuelve a abrir en una terminal para ver el avance.
if [ ! -t 1 ] && [ -z "$JOAD_EN_TERMINAL" ]; then
  export JOAD_EN_TERMINAL=1
  for t in x-terminal-emulator gnome-terminal mate-terminal xfce4-terminal konsole xterm; do
    if command -v "$t" >/dev/null 2>&1; then
      case "$t" in
        gnome-terminal) exec gnome-terminal -- "$PWD/probar-linux.sh" "$@" ;;
        *) exec "$t" -e "$PWD/probar-linux.sh" "$@" ;;
      esac
    fi
  done
fi

if [ -z "$DISPLAY" ]; then
  echo "No encuentro la pantalla (DISPLAY). Ábrelo desde el escritorio, no por SSH."
  read -r -p "Enter para cerrar"; exit 1
fi

UV_DIR="$PWD/.uv"
export UV_CACHE_DIR="$UV_DIR/cache" UV_PYTHON_INSTALL_DIR="$UV_DIR/python"
UV_URL="https://github.com/astral-sh/uv/releases/latest/download/uv-x86_64-unknown-linux-gnu.tar.gz"
if [ ! -x "$UV_DIR/uv" ]; then
  echo "Preparando el probador por primera vez (descarga uv de GitHub astral-sh)..."
  mkdir -p "$UV_DIR"
  if command -v curl >/dev/null 2>&1; then
    curl -fsSL "$UV_URL" -o "$UV_DIR/uv.tar.gz"
  elif command -v wget >/dev/null 2>&1; then
    wget -q "$UV_URL" -O "$UV_DIR/uv.tar.gz"
  else
    python3 -c "import sys,urllib.request;urllib.request.urlretrieve(sys.argv[1],sys.argv[2])" "$UV_URL" "$UV_DIR/uv.tar.gz"
  fi
  tar -xzf "$UV_DIR/uv.tar.gz" -C "$UV_DIR" --strip-components=1 && rm -f "$UV_DIR/uv.tar.gz" \
    || { echo "No pude descargar uv. Revisa tu internet."; read -r -p "Enter para cerrar"; exit 1; }
fi
chmod +x probador.py 2>/dev/null
"$UV_DIR/uv" run --no-project --python 3.12 --with portablemc==5.0.6 ./probador.py "$@"
read -r -p "Enter para cerrar"
