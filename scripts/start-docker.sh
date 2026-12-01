#!/usr/bin/env bash
# Démarrage progressif du système sur un poste disposant de peu de mémoire (8 Go).
# Les conteneurs sont lancés par vagues ; chaque vague attend l'état « healthy » de la précédente,
# ce qui évite que dix JVM compilent leur code en même temps.
# Usage : bash scripts/start-docker.sh [--no-build]
set -euo pipefail
cd "$(dirname "$0")/.."

BUILD="--build"
if [[ "${1:-}" == "--no-build" ]]; then
  BUILD=""
fi

wait_healthy() {
  for service in "$@"; do
    printf 'Attente de %s' "$service"
    for _ in $(seq 1 90); do
      state=$(docker inspect -f '{{if .State.Health}}{{.State.Health.Status}}{{else}}{{.State.Status}}{{end}}' "$service" 2>/dev/null || true)
      if [[ "$state" == "healthy" || "$state" == "running" && "$service" =~ ^(axonserver|keycloak)$ ]]; then
        echo " : $state"
        continue 2
      fi
      printf '.'
      sleep 5
    done
    echo " : délai dépassé"
    return 1
  done
}

start() {
  # shellcheck disable=SC2086
  docker compose up -d $BUILD --no-deps "$@"
}

echo "1/5 Infrastructure : MySQL, Axon Server, Kafka, Keycloak"
start mysql axonserver kafka keycloak
wait_healthy mysql kafka axonserver keycloak

echo "2/5 Services techniques : Config et Eureka"
start config-service discovery-service
wait_healthy config-service discovery-service

echo "3/5 Parties requête (projections MySQL)"
start customer-query-service inventory-query-service order-query-service
wait_healthy customer-query-service inventory-query-service order-query-service

echo "4/5 Parties commande (agrégats, saga)"
start customer-command-service inventory-command-service order-command-service
wait_healthy customer-command-service inventory-command-service order-command-service

echo "5/5 Analytics, Gateway et frontend"
start analytics-service gateway-service frontend
docker compose ps --format 'table {{.Name}}\t{{.Status}}'
echo "Vérifier la disponibilité : python scripts/wait-ready.py"
