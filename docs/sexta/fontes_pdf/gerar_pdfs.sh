#!/usr/bin/env bash
# Gera os 2 PDFs (docs/GUIA_APRESENTACAO_PROFESSOR.pdf e docs/EXPLICACAO_DOS_CODIGOS.pdf) com o Chrome, sem internet.
# Uso (Git Bash, na pasta do projeto): bash docs/fontes_pdf/gerar_pdfs.sh
set -e
cd "$(dirname "$0")"
CHROME="/c/Program Files/Google/Chrome/Application/chrome.exe"
[ -x "$CHROME" ] || CHROME="/c/Program Files (x86)/Microsoft/Edge/Application/msedge.exe"
AQUI="$(pwd -W 2>/dev/null || pwd)"
gerar() {
  # Perfil temporário: não mexe no Chrome aberto e não trava se ele já estiver rodando
  timeout 90 "$CHROME" --headless=new --disable-gpu --no-pdf-header-footer --allow-file-access-from-files \
    --user-data-dir="${TEMP:-/tmp}/chrome-pdf-rota" --no-first-run --disable-extensions \
    --print-to-pdf="$AQUI/../$2" "file:///$AQUI/$1" 2>/dev/null
  echo "gerado docs/$2"
}
gerar guia_apresentacao.html GUIA_APRESENTACAO_PROFESSOR.pdf
gerar explicacao_dos_codigos.html EXPLICACAO_DOS_CODIGOS.pdf
