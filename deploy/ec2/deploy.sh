#!/usr/bin/env bash
set -euo pipefail

modo=${1:-desplegar}
case "$modo" in
  desplegar|--check|--verify) ;;
  *)
    printf 'Uso: bash deploy/ec2/deploy.sh [--check|--verify]\n' >&2
    exit 2
    ;;
esac
if (( $# > 1 )); then
  printf 'Pasá un solo modo de ejecución.\n' >&2
  exit 2
fi

cd -- "$(dirname -- "$0")/../.."
servicios=(
  autenticacion-service logistica-service incentivos-service
  notificaciones-service donaciones-service web-client
)

dc() {
  docker compose -f compose.yaml -f compose.logs.yaml -f compose.traces.yaml \
    -f deploy/ec2/compose.https.yaml --profile observabilidad --profile redes "$@"
}

validar_configuracion() {
  dc config --quiet
  dc run --rm --no-deps -T --entrypoint caddy caddy \
    validate --config /etc/caddy/Caddyfile --adapter caddyfile </dev/null
  dc run --rm --no-deps -T --entrypoint /bin/promtool prometheus \
    check config /etc/prometheus/prometheus.yml </dev/null
}

reintentar() {
  local mensaje=$1 intento
  shift
  for intento in {1..12}; do
    if "$@"; then
      return 0
    fi
    if (( intento < 12 )); then
      sleep 3
    fi
  done
  printf '%s\n' "$mensaje" >&2
  return 1
}

verificar_https() {
  local dominio=$1 respuesta ruta
  respuesta=$(curl -fsS --max-time 8 -o /dev/null -w '%{http_code} %{redirect_url}' "http://$dominio/") || return
  if [[ "$respuesta" != "308 https://$dominio/" ]]; then
    printf 'Respuesta HTTP inesperada para /: %s\n' "$respuesta" >&2
    return 1
  fi
  for ruta in '/' '/login'; do
    respuesta=$(curl -fsS --max-time 8 -o /dev/null -w '%{http_code}' "https://$dominio$ruta") || return
    if [[ "$respuesta" != 200 ]]; then
      printf 'Respuesta HTTPS inesperada para %s: %s\n' "$ruta" "$respuesta" >&2
      return 1
    fi
  done
}

verificar_series() {
  local endpoint=$1 consulta=$2 etiqueta=$3
  dc exec -T web-client curl -fsSG --max-time 8 --data-urlencode "query=$consulta" "$endpoint" </dev/null \
    | python3 -c '
import json
import sys

etiqueta, *servicios = sys.argv[1:]
datos = json.load(sys.stdin)["data"]["result"]
presentes = {serie["metric"].get(etiqueta) for serie in datos if float(serie["value"][1]) >= 1}
faltantes = sorted(set(servicios) - presentes)
if faltantes:
    sys.exit("Servicios pendientes: " + ", ".join(faltantes))
' "$etiqueta" "${servicios[@]}"
}

verificar_despliegue() {
  local dominio servicio contenedor estado marca
  dominio=$(dc config --format json | python3 -c 'import json, sys; print(json.load(sys.stdin)["services"]["caddy"]["environment"]["DONATRACK_HOST"])')
  reintentar 'Falló la verificación de HTTP y HTTPS.' verificar_https "$dominio"
  printf 'HTTPS: redirección HTTP 308 y respuestas 200 en / y /login.\n'

  for servicio in "${servicios[@]}"; do
    contenedor=$(dc ps -q "$servicio")
    estado=$(docker inspect --format '{{.State.Health.Status}} {{.HostConfig.LogConfig.Type}}' "$contenedor")
    if [[ "$estado" != 'healthy fluentd' ]]; then
      printf '%s tiene estado o driver inesperado: %s\n' "$servicio" "$estado" >&2
      return 1
    fi
  done
  printf 'Docker: seis aplicaciones saludables con envío de logs configurado.\n'

  dc exec -T web-client curl -fsS --retry 8 --retry-delay 2 --retry-connrefused --max-time 8 -o /dev/null http://tempo:3200/ready </dev/null
  dc exec -T web-client curl -fsS --retry 8 --retry-delay 2 --retry-connrefused --max-time 8 -o /dev/null http://grafana:3000/api/health </dev/null
  reintentar 'Prometheus no pudo recolectar las métricas de las seis aplicaciones.' \
    verificar_series http://prometheus:9090/api/v1/query 'up{job=~"web-client|.*-service"}' job
  printf 'Prometheus: seis aplicaciones UP.\n'

  marca="prueba_despliegue_$(date -u +%s%N)"
  for servicio in "${servicios[@]}"; do
    dc exec -T "$servicio" sh -c 'printf "%s INFO [verificacion] %s\n" "$1" "$2" > /proc/1/fd/1' \
      sh "$(date -u +%FT%TZ)" "$marca" </dev/null
  done
  reintentar 'Loki no recibió la marca de las seis aplicaciones.' \
    verificar_series http://loki:3100/loki/api/v1/query \
    "sum by (service) (count_over_time({job=\"donatrack\"} |= \"$marca\" [5m]))" service
  printf 'Loki: marca de prueba %s recibida de las seis aplicaciones.\n' "$marca"
}

if [[ "$modo" == --check ]]; then
  validar_configuracion
  exit 0
fi

if [[ "$modo" == --verify ]]; then
  verificar_despliegue
  exit 0
fi

exec 9>"$(git rev-parse --git-path deploy-ec2.lock)"
if ! flock -n 9; then
  printf 'Ya hay un despliegue en curso desde este repositorio.\n' >&2
  exit 1
fi

printf 'Versión a desplegar: %s\n' "$(git rev-parse --short HEAD)"
validar_configuracion
dc images
dc build "${servicios[@]}"
dc up -d --no-deps --wait --wait-timeout 180 mongo rabbitmq prometheus loki fluent-bit tempo grafana n8n

for servicio in "${servicios[@]}"; do
  dc up -d --no-build --no-deps --wait --wait-timeout 180 "$servicio"
done

dc up -d --no-deps --wait --wait-timeout 180 nginx
dc up -d --no-deps --wait --wait-timeout 180 caddy
dc exec -T caddy caddy reload --config /etc/caddy/Caddyfile --adapter caddyfile </dev/null
dc kill -s SIGHUP prometheus
verificar_despliegue
