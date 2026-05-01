#!/bin/bash

# Lancer Docker Compose pour les dépendances (ex: base de données)
docker compose up -d

# Attendre que les services Docker soient prêts (optionnel)
sleep 5

# Lancer Quarkus en mode dev
./mvnw quarkus:dev
