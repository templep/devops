#!/bin/bash
echo "[+] Tests Falco sur db, etherpad, mail..."
test_container() {
  local container=$1
  echo -e "\n[+] Test du conteneur : $container"
  docker exec "$container" sh -c "
    cat /etc/shadow 2>/dev/null || echo 'Fichier introuvable.'
    echo 'test' > /tmp/test_falco 2>/dev/null || echo 'Échec écriture.'
    /bin/sh -c 'echo test' 2>/dev/null || echo 'Échec shell.'"
  sleep 2  
}

for container in pr_devops-db-1 vault pr_devops-mail-1 sonarqube ; do
  test_container "$container"
done

docker logs falco >> "falco_tests.txt" 2>&1

echo "[+] Tests terminés. Résultats dans falco_tests.txt"
