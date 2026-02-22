#!/bin/bash

# Lance tous les services du projet microservices.
# Usage: ./start-services.sh [--scenario 1|2|3]
#   S1 = 1 instance par service (defaut)
#   S2 = 2 instances par service
#   S3 = 3 instances par service (config complete pour les tests JMeter)

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
SCENARIO=3

while [[ $# -gt 0 ]]; do
  case "$1" in
    --scenario) SCENARIO="$2"; shift 2 ;;
    *) echo "Argument inconnu: $1" >&2; exit 1 ;;
  esac
done

PIDS=()

run() {
  local dir="$1"
  local port="$2"  # vide = port par defaut du service
  cd "${ROOT}/services/${dir}"
  if [[ -z "$port" ]]; then
    mvn spring-boot:run -q &
  else
    mvn spring-boot:run -q -Dspring-boot.run.arguments="--server.port=${port}" &
  fi
  PIDS+=($!)
  cd "$ROOT"
}

stop_all() {
  echo ""
  echo "Arret des services..."
  for pid in "${PIDS[@]}"; do kill "$pid" 2>/dev/null; done
}
trap stop_all INT TERM

echo "Demarrage scenario S${SCENARIO}..."

# Eureka en premier, les autres services en dependent
run eureka-server; sleep 15

# Produits
run produits-service;       sleep 10
[[ $SCENARIO -ge 2 ]] && { run produits-service 8086; sleep 5; }
[[ $SCENARIO -ge 3 ]] && { run produits-service 8087; sleep 5; }
run produits-lb-service;    sleep 10

# Factures
run facture-service;        sleep 10
[[ $SCENARIO -ge 2 ]] && { run facture-service 8088; sleep 5; }
[[ $SCENARIO -ge 3 ]] && { run facture-service 8089; sleep 5; }
run facture-lb-service;     sleep 10

# Monitor
run monitor-service;        sleep 5

echo ""
echo "Tous les services sont up (scenario S${SCENARIO})"
echo "  Eureka   : http://localhost:8761"
echo "  Produits : http://localhost:8082/produits"
echo "  Factures : http://localhost:8085/factures"
echo "  Monitor  : http://localhost:9090"
echo "Ctrl+C pour tout arreter."

wait
