#!/usr/bin/env bash
set -euo pipefail

PATIENT="Smoke Test $(date +%s)"
mongo() { docker compose exec -T mongo mongosh --quiet CARS --eval "$1"; }

echo "Inserting a report for '$PATIENT' (requested hospital: HOSPITAL3)..."
mongo "db.Accidents.insertOne({patientName: '$PATIENT', isProcessed: false, injuries: ['HEAD'],
  time: NumberLong(Date.now()), description: 'smoke test', hospitalName: 'HOSPITAL3',
  sex: 'OTHER', severity: NumberInt(2)})" > /dev/null

for attempt in $(seq 1 20); do
  result=$(mongo "const a = db.Accidents.findOne({patientName: '$PATIENT'}); print(a.isProcessed + ' ' + a.hospitalName)")
  if [[ "$result" == true* ]]; then
    echo "OK: processed by the server, destination ${result#true }"
    exit 0
  fi
  sleep 1
done

echo "FAILED: the report was not processed within 20 seconds"
docker compose logs server
exit 1
