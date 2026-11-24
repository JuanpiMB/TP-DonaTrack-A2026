# Trazas de DonaTrack

Al abrir Administración → Donaciones, `web-client` hace varias consultas a `donaciones-service`.
Ambos servicios comparten el `traceId`. Cada tramo tiene un `spanId` y registra cuándo empezó,
cuánto duró y el resultado. OpenTelemetry envía los tramos por OTLP a Tempo. Grafana consulta
Tempo para mostrar su relación y permite buscar el mismo `traceId` en Loki.

## Levantar las trazas en local

Desde la raíz del repositorio, con el `.env` local que usa el equipo y Docker iniciado:

```powershell
$env:TRACING_SAMPLE_PROBABILITY = '1.0'
docker compose -f compose.yaml -f compose.logs.yaml -f compose.traces.yaml --profile mysql-local --profile observabilidad up -d --build --wait
```

`mysql-local` activa la base incluida en Compose. Si el `.env` apunta a una base externa,
omití ese perfil. El muestreo predeterminado es `0.1` y `1.0` guarda todas las solicitudes para
la demo. Tempo retiene las trazas durante 72 horas.

## Ver una solicitud en Grafana

1. Entrá con una cuenta administradora de DonaTrack. En local, abrí **Administración → Donaciones**
   en `http://127.0.0.1:8086/admin/donaciones` o usá el valor de `WEB_PUERTO` de tu `.env`.
2. Abrí Grafana en `http://127.0.0.1:3000` o en el puerto de tu `.env`. En AWS, usá el túnel SSH
   y abrí `http://127.0.0.1:13000`. Usá las credenciales de Grafana del entorno.
3. Entrá en **Explore → Tempo DonaTrack**, seleccioná los últimos 15 minutos y ejecutá esta
   consulta TraceQL. La exportación puede tardar unos segundos.

   ```traceql
   { resource.service.name = "web-client" && span.uri = "/admin/donaciones" }
   ```

4. Abrí un resultado y expandí los tramos de `web-client` y `donaciones-service`. Revisá la
   duración de cada uno y copiá el `Trace ID` completo.
5. En **Explore → Loki DonaTrack**, pegá el valor copiado en la consulta. Las dos aplicaciones
   escriben `evento=donaciones_listadas` cuando el listado termina correctamente.

   ```logql
   {job="donatrack", service=~"web-client|donaciones-service"} |= "traceId=PEGAR_ID" |= "evento=donaciones_listadas"
   ```

## Comandos para EC2

El comando incluye HTTPS para conservar los puertos y el proxy ya configurados en la instancia.
Después de actualizar `develop`, ejecutalo desde `~/donatrack`.

```bash
dc() {
  docker compose -f compose.yaml -f compose.logs.yaml -f compose.traces.yaml \
    -f "$HOME/donatrack-https/compose.https.yaml" --profile observabilidad "$@"
}
dc config --quiet
dc build web-client donaciones-service
dc up -d --no-deps tempo
dc exec -T web-client curl -fsS --retry 10 --retry-delay 2 --retry-connrefused http://tempo:3200/ready
dc up -d --no-build --no-deps --wait web-client donaciones-service grafana
```

Para ensayar el caso de error, detené Donaciones en local, volvé a abrir la vista y consultá
el tramo de la llamada interna en Tempo. Levantá Donaciones y repetí la consulta para mostrar
la recuperación. Hacé la demo de AWS con el servicio operativo.
