#!/usr/bin/env bash

echo '** Stopping Postgres Service hosted on Docker **'
CONTAINER=returnception-postgres
docker stop ${CONTAINER}
echo '** Done stopping Postgres Service hosted on Docker **'

