#!/usr/bin/env bash
# Auxiliar do sudo -A; não execute manualmente (a resposta vai ao stdout do executante).
set -euo pipefail
: "${PROSA_ASKPASS_JAVA:?Ambiente do Prosa Code indisponível}"
: "${PROSA_ASKPASS_CLASSES:?Classes do Prosa Code indisponíveis}"
exec "$PROSA_ASKPASS_JAVA" -cp "$PROSA_ASKPASS_CLASSES" br.edu.login.SolicitarSudo
