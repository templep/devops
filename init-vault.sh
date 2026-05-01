#!/bin/bash

#Configuration
VAULT_CONTAINER="vault"
ROOT_TOKEN="myroot" # C'est le token défini dans ton docker-compose
VAULT_EXEC="docker exec -e VAULT_TOKEN=$ROOT_TOKEN $VAULT_CONTAINER vault"
SECRET_PATH="secret"
APIKEY_FILE="./api/APIKEY.txt"

echo "Vérification de l'état de Vault..."

#Wait
until docker exec $VAULT_CONTAINER vault status > /dev/null 2>&1; do
  echo "Vault est en cours de démarrage..."
  sleep 2
done

echo "Vault est prêt. Configuration des secrets"

#Activation moteur de secrets
if ! $VAULT_EXEC secrets list | grep -q "${SECRET_PATH}/"; then
    echo "Activation du moteur de secrets ${SECRET_PATH}"
    $VAULT_EXEC secrets enable -path=$SECRET_PATH kv-v2
else
    echo "Le moteur de secrets ${SECRET_PATH} est déjà activé."
fi

#Gestion de APIKEY
if [ -f "$APIKEY_FILE" ]; then
    echo "\nInjection de l'APIKEY dans Vault"
    APIKEY_VALUE=$(cat "$APIKEY_FILE")
    $VAULT_EXEC kv put $SECRET_PATH/APIKEY key="$APIKEY_VALUE"
    echo "Succès : Secret APIKEY ajouté."
else
    echo "Erreur : $APIKEY_FILE introuvable."
    exit 1
fi

#Base de données
echo "\nBase de données : nettoyage et initialisation de la clé"
rm -rf ./api/mysql_encryption_keys.key

$VAULT_EXEC kv put secret/mysql-credentials \
    root_password="super-secret-root-password" \
    db_user="tlc_user" \
    db_password="tlc-password-123"

DB_KEY=$(openssl rand -hex 32)
printf '{"keys": [{"id": "1", "key": "%s"}]}' "$DB_KEY" > ./api/mysql_encryption_keys.key
chmod 600 ./api/mysql_encryption_keys.key

echo "Génération du fichier .env à partir de Vault"

ROOT_PW=$($VAULT_EXEC kv get -field=root_password secret/mysql-credentials)
DB_USER=$($VAULT_EXEC kv get -field=db_user secret/mysql-credentials)
DB_PASS=$($VAULT_EXEC kv get -field=db_password secret/mysql-credentials)

echo "MYSQL_ROOT_PASSWORD=$ROOT_PW" > .env
echo "MYSQL_PASSWORD=$DB_PASS" >> .env
echo "MYSQL_USER=$DB_USER" >> .env
echo "MYSQL_DATABASE=tlc" >> .env

echo "Terminé ! Vérification du fichier .env :"
cat .env