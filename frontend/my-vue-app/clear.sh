#!/usr/bin/env bash

# Interrompe l'esecuzione in caso di errori critici
set -euo pipefail

echo "==> Arresto e rimozione dei container e delle reti..."
# 'down' ferma i container e rimuove le reti virtuali
# Con '--remove-orphans' rimuove anche eventuali vecchi container dimenticati
docker compose down --remove-orphans

# Opzionale: pulizia rapida dei container/volumi orfani
if [[ "${1:-}" == "--hard" || "${1:-}" == "-f" ]]; then
  echo "==> [PULIZIA PROFONDA] Rimozione volumi anonimi e cache dei container spenti..."
  # Rimuove i volumi anonimi del compose (utile se cambi dipendenze npm)
  docker compose down -v --remove-orphans
  # Rimuove immagini "dangling" (build intermedie non più etichettate)
  docker image prune -f
fi

echo "✔ Pulizia completata con successo."
