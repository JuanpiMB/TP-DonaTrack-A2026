#!/usr/bin/env bash
# Deja todos los servicios sin datos: backup, borrado de MySQL/Mongo, vaciado de colas y esquemas vacíos.
# Uso: scripts/reset-datos.sh [--si]
set -euo pipefail
export MSYS_NO_PATHCONV=1

RAIZ="$(cd "$(dirname "$0")/.." && pwd)"
MYSQL_CONTAINER="${MYSQL_CONTAINER:-$(docker ps --format '{{.Names}}' | grep -m1 -xE 'base_donaciones|donatrack-mysql' || true)}"
MONGO_CONTAINER="${MONGO_CONTAINER:-donatrack-mongo}"
RABBIT_CONTAINER="${RABBIT_CONTAINER:-donatrack-rabbitmq}"
MONGO_USER="${MONGO_USER:-donatrack}"
MONGO_PASS="${MONGO_PASS:-donatrack}"
MONGO_DB="${MONGO_DB:-logistica-db}"
BACKUP_DIR="${BACKUP_DIR:-$HOME/donatrack-backups}"
ESQUEMAS=(donatrack_donaciones donatrack_incentivos donatrack_notificaciones donatrack_autenticacion)
PUERTOS=(8080 8081 8082 8084 8085 8086)

mysql_root() {
  docker exec "$MYSQL_CONTAINER" sh -c 'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" exec mysql -uroot --default-character-set=utf8mb4 "$@"' sh "$@"
}

mysql_root_archivo() {
  docker exec -i "$MYSQL_CONTAINER" sh -c 'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" exec mysql -uroot --default-character-set=utf8mb4' < "$1"
}

mongo_eval() {
  docker exec "$MONGO_CONTAINER" mongosh -u "$MONGO_USER" -p "$MONGO_PASS" --authenticationDatabase admin --quiet --eval "$1"
}

colas() {
  docker exec "$RABBIT_CONTAINER" rabbitmqctl list_queues --quiet --no-table-headers name messages 2>/dev/null
}

for contenedor in "$MYSQL_CONTAINER" "$MONGO_CONTAINER" "$RABBIT_CONTAINER"; do
  if [ -z "$contenedor" ] || ! docker ps --format '{{.Names}}' | grep -qx "$contenedor"; then
    echo "No está corriendo el contenedor '${contenedor:-MySQL}'." >&2
    exit 1
  fi
done

echo "== Se va a borrar =="
echo "MySQL ($MYSQL_CONTAINER):"
lista=$(printf "'%s'," "${ESQUEMAS[@]}")
mysql_root -t -e "SELECT table_schema AS esquema, COUNT(*) AS tablas, SUM(table_rows) AS filas_aprox
  FROM information_schema.tables WHERE table_schema IN (${lista%,}) GROUP BY table_schema;"
echo "Mongo ($MONGO_CONTAINER), base $MONGO_DB:"
mongo_eval "const d=db.getSiblingDB('$MONGO_DB'); d.getCollectionNames().forEach(c=>print('  '+c+': '+d[c].countDocuments()))"
echo "Mensajes en colas de RabbitMQ ($RABBIT_CONTAINER):"
colas | awk '$2 > 0 {print "  "$1": "$2}'
echo

activos=()
for puerto in "${PUERTOS[@]}"; do
  if (exec 3<>"/dev/tcp/localhost/$puerto") 2>/dev/null; then
    activos+=("$puerto")
  fi
done
if [ ${#activos[@]} -gt 0 ]; then
  echo "Hay servicios levantados en los puertos: ${activos[*]}. Bajalos antes de resetear." >&2
  exit 1
fi

if [ "${1:-}" != "--si" ]; then
  read -r -p "Escribí BORRAR para continuar: " respuesta || respuesta=""
  if [ "$respuesta" != "BORRAR" ]; then
    echo "Cancelado, no se tocó nada."
    exit 0
  fi
fi

marca=$(date +%Y%m%d-%H%M%S)
mkdir -p "$BACKUP_DIR"
echo "== Backup en $BACKUP_DIR =="
docker exec "$MYSQL_CONTAINER" sh -c 'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" exec mysqldump -uroot --single-transaction --databases "$@"' sh "${ESQUEMAS[@]}" \
  > "$BACKUP_DIR/mysql-$marca.sql"
docker exec "$MONGO_CONTAINER" mongodump -u "$MONGO_USER" -p "$MONGO_PASS" --authenticationDatabase admin \
  --db "$MONGO_DB" --archive --gzip --quiet > "$BACKUP_DIR/mongo-$marca.archive.gz"
ls -lh "$BACKUP_DIR"/*"$marca"*

echo "== Borrando =="
for esquema in "${ESQUEMAS[@]}"; do
  mysql_root -e "DROP DATABASE IF EXISTS \`$esquema\`;"
done
mongo_eval "db.getSiblingDB('$MONGO_DB').dropDatabase()" > /dev/null
colas | awk '{print $1}' | while read -r cola; do
  docker exec "$RABBIT_CONTAINER" rabbitmqctl purge_queue "$cola" --quiet > /dev/null
done

echo "== Recreando esquemas vacíos =="
mysql_root_archivo "$RAIZ/init/01-schemas.sql"

echo
echo "Listo. Al levantar los servicios se recrean las tablas, el admin, las categorías y las misiones/insignias."
echo "Faltan cargar a mano: camiones, choferes, entidades con necesidades y donantes."
echo "Backup: $BACKUP_DIR/mysql-$marca.sql y $BACKUP_DIR/mongo-$marca.archive.gz"
