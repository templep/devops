#!/bin/bash

API="http://localhost:8080"
ROUNDS=50   # on fixe le nombre de cycles à 50

echo "Démarrage du test de charge ($ROUNDS cycles)..."

for i in $(seq 1 $ROUNDS); do
  echo "--- Cycle $i ---"

  # 1) Lister les sondages (GET)
  curl -s "$API/api/polls" > /dev/null

  # 2) Créer un sondage (POST)
  POLL_ID=$(curl -s -X POST "$API/api/polls" \
    -H "Content-Type: application/json" \
    -d '{
      "title": "Test Poll '"$i"'",
      "description": "Load test poll",
      "adminMail": "admin@test.com",
      "adminName": "Admin Test"
    }' | grep -o '"id":[0-9]*' | grep -o '[0-9]*')

  echo " Poll créé : ID=$POLL_ID"

  # 3) Lire le sondage créé
  if [ -n "$POLL_ID" ]; then
    curl -s "$API/api/polls/$POLL_ID" > /dev/null
  fi

  # 4) Health check
  curl -s "$API/q/health" > /dev/null

  # 5) Métriques
  curl -s "$API/q/metrics" > /dev/null

  # 6) Simuler une erreur 404
  curl -s "$API/api/polls/99999" > /dev/null

  sleep 0.5  # On fait une pause entre chaque cycle
done

echo ""
echo "Test terminé ! Ouvre maintenant :"
echo "   - Grafana   : http://localhost:3000"
echo "   - Jaeger    : http://localhost:16686"
echo "   - Prometheus: http://localhost:9090"