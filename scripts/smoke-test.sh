#!/usr/bin/env bash
set -euo pipefail

API="${CARS_API_URL:-http://localhost:8080}"
mongo() { docker compose exec -T mongo mongosh --quiet CARS --eval "$1"; }

PATIENT="Smoke Test $(date +%s)"
echo "[1] Inserting a report for '$PATIENT' in MongoDB (requested hospital: HOSPITAL3)..."
mongo "db.Accidents.insertOne({patientName: '$PATIENT', isProcessed: false, injuries: ['HEAD'],
  time: NumberLong(Date.now()), description: 'smoke test', hospitalName: 'HOSPITAL3',
  sex: 'OTHER', severity: NumberInt(2)})" > /dev/null

routed=""
for attempt in $(seq 1 20); do
  result=$(mongo "const a = db.Accidents.findOne({patientName: '$PATIENT'}); print(a.isProcessed + ' ' + a.hospitalName)")
  if [[ "$result" == true* ]]; then routed="${result#true }"; break; fi
  sleep 1
done
[[ -n "$routed" ]] || { echo "FAILED: report not processed within 20 s"; docker compose logs server; exit 1; }
echo "[1] OK: routed by the server to $routed"

echo "[2] Waiting for the API health check..."
for attempt in $(seq 1 30); do
  curl -fsS "$API/health" > /dev/null 2>&1 && break
  sleep 1
done
echo "[2] GET /health -> $(curl -fsS "$API/health")"

created=$(curl -fsS -X POST "$API/accidents" -H "Content-Type: application/json" \
  -d '{"patientName":"API Smoke Test","severity":1,"sex":"FEMALE","injuries":["HEAD","CHEST"],"description":"smoke test"}')
echo "[2] POST /accidents -> $created"
id=$(echo "$created" | sed -E 's/.*"id":"([0-9a-f]{24})".*/\1/')

invalid_status=$(curl -s -o /dev/null -w "%{http_code}" -X POST "$API/accidents" \
  -H "Content-Type: application/json" -d '{"patientName":"X","severity":9}')
echo "[2] POST /accidents with severity 9 -> HTTP $invalid_status (expected 422)"
[[ "$invalid_status" == "422" ]] || { echo "FAILED: invalid report not rejected"; exit 1; }

for attempt in $(seq 1 20); do
  status=$(curl -fsS "$API/accidents/$id")
  if [[ "$status" == *'"processed":true'* ]]; then
    echo "[2] GET /accidents/$id -> $status"
    echo "OK: all smoke tests passed"
    exit 0
  fi
  sleep 1
done
echo "FAILED: the API report was not processed within 20 s"
docker compose logs server api
exit 1
