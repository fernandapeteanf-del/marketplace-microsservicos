#!/bin/sh
set -eu

# Render fornece uma URI PostgreSQL. O JDBC recebe o endereço sem credenciais.
if [ -z "${DB_URL:-}" ] && [ -n "${RENDER_POSTGRES_URI:-}" ]; then
    case "$RENDER_POSTGRES_URI" in
        postgresql://*@*)
            DB_URL="jdbc:postgresql://${RENDER_POSTGRES_URI##*@}"
            export DB_URL
            ;;
        *)
            echo 'Formato inesperado da URI interna do PostgreSQL.' >&2
            exit 1
            ;;
    esac
fi

exec java -jar /app/app.jar "$@"
