#!/usr/bin/env bash

if [[ "$OSTYPE" == "linux-gnu" ]]; then
  DO=docker
elif [[ "$OSTYPE" == "darwin"* ]]; then
  DO=podman
fi

echo "** Starting Postgres Service Container using $DO **"

# Drops existing container with Postgres, and recreates it.
# Use whenever you need the DB to be running.

IMAGE=postgres
CONTAINER=chat-backend-postgres
DATABASE_PORT=5439
POSTGRES_USER=postgres
POSTGRES_PASSWORD=postgres
POSTGRES_VERSION=16
POSTGRES_SPECIFIC=${IMAGE}:${POSTGRES_VERSION}
# Cleanup
echo "Stopping existing postgres"
$DO stop ${CONTAINER} >/dev/null
$DO rm ${CONTAINER} >/dev/null

#the image is pulled from the public $DO library
$DO image pull $POSTGRES_SPECIFIC
$DO run -d --name ${CONTAINER} -e POSTGRES_PASSWORD=${POSTGRES_PASSWORD} -p ${DATABASE_PORT}:5432 $POSTGRES_SPECIFIC >/dev/null

echo "Waiting for postgres to be up"
while ! $DO exec ${CONTAINER} psql -U ${POSTGRES_USER} -c 'SELECT 1' 2>/dev/null >/dev/null; do
  sleep 0.1
done
echo "Increasing Max_connections in postgres Config"
TARGET_MAX_CONNECTIONS=1000
$DO exec ${CONTAINER} sed -i "s/max_connections = 100/max_connections = ${TARGET_MAX_CONNECTIONS}/g" /var/lib/postgresql/data/postgresql.conf
echo "Restarting Postgres service"
$DO restart ${CONTAINER}
echo "Maximum Connections is" $($DO exec ${CONTAINER} psql -U ${POSTGRES_USER} -t -c 'SHOW max_connections;')
sleep 2 # Seems like JDBC initialises more slowly than PSQL
echo "Postgres is up"

echo '** Postgres Service on Docker is up **'
