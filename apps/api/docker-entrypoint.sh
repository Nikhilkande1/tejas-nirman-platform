#!/bin/sh
set -eu

# Convert Vercel/Supabase/Neon libpq POSTGRES_URL or DATABASE_URL into Spring JDBC variables if TN_DB_URL is not already set.
if [ -z "${TN_DB_URL:-}" ]; then
  RAW_URL="${POSTGRES_URL_NON_POOLING:-${POSTGRES_URL:-${DATABASE_URL:-}}}"
  if [ -n "$RAW_URL" ]; then
    CLEAN_URL="${RAW_URL#postgresql://}"
    CLEAN_URL="${CLEAN_URL#postgres://}"
    if echo "$CLEAN_URL" | grep -q "@"; then
      CREDS="${CLEAN_URL%%@*}"
      HOST_AND_PATH="${CLEAN_URL#*@}"
      if [ -z "${TN_DB_USERNAME:-}" ]; then
        export TN_DB_USERNAME="${CREDS%%:*}"
      fi
      if [ -z "${TN_DB_PASSWORD:-}" ] && echo "$CREDS" | grep -q ":"; then
        export TN_DB_PASSWORD="${CREDS#*:}"
      fi
    else
      HOST_AND_PATH="$CLEAN_URL"
    fi
    if echo "$HOST_AND_PATH" | grep -q "?"; then
      export TN_DB_URL="jdbc:postgresql://${HOST_AND_PATH}&sslmode=require"
    else
      export TN_DB_URL="jdbc:postgresql://${HOST_AND_PATH}?sslmode=require"
    fi
  fi
fi

# Activate prod profile on cloud unless explicitly overridden
export SPRING_PROFILES_ACTIVE="${SPRING_PROFILES_ACTIVE:-prod}"
export PORT="${PORT:-8080}"

exec java -XX:MaxRAMPercentage=75.0 -jar /app/app.jar
