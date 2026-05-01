#!/bin/bash

docker-compose down
touch .env

echo "--- Démarrage de Vault ---"
docker-compose up -d vault

echo "--- Configuration des secrets et des clés ---"
bash init-vault.sh

echo "--- Démarrage de la base de données (MySQL 9) ---"
docker-compose up -d db

echo "--- Démarrage des applications ---"
docker-compose up -d

echo "--- Stack déployée avec succès ! ---"