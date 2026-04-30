# DoodleStudent – DevOps Project

**Membres de l'équipe :** MEZIANE Zakariae - ALIOUA Nordine - NOUMDEM Karl

## Presentation
DoodleStudent est une application micro-services composée d'un backend, d'un frontend et de services tiers. Ce projet a été modernisé avec une approche DevOps afin d'améliorer l'automatisation, la reproductibilité, la résilience et la maintenabilité.

## Architecture
L'application est composée des services suivants :
- Frontend : Application Angular servie via Nginx
- Backend : API Quarkus (Java)
- Base de données : MySQL
- Services externes : Etherpad (édition collaborative) et SMTP (gestion des e-mails)

## Lancer le projet

### Avec Docker Compose
```bash
docker-compose up -d
```
Lance automatiquement tous les services et réseaux isolés.

### Avec Ansible (déploiement automatisé)
```bash
ansible-playbook -i infra/ansible/inventory.ini infra/ansible/playbook.yml
```
Automatise l'installation de Docker, la configuration et le lancement du projet.

---

## 1. Conteneurisation & Orchestration

### Dockerisation Multi-Stage
Nous avons implémenté des Dockerfiles multi-stages pour optimiser les performances et la sécurité :
- Backend (api/Dockerfile) : Stage Build (Maven + JDK 17) et Stage Run (JRE léger). Ajout de iproute2 pour le Chaos Engineering.
- Frontend (front/Dockerfile) : Stage Build (Node 18) et Stage Run (Nginx Alpine).

### Orchestration avec Docker Compose
Le fichier docker-compose.yaml permet de piloter les services (db, backend, frontend, etherpad, mail) de manière isolée et reproductible.

---

## 2. Gestion de Configuration (Configuration Management)

### Fichier .env
Les variables sensibles sont externalisées (mots de passe, ports, URLs) pour éviter le hardcoding et faciliter la configuration selon l'environnement.

### Automatisation avec Ansible
Une structure Ansible a été mise en place pour gérer l'Infrastructure as Code (IaC) :
- inventory.ini : Définition des environnements.
- group_vars/ : Centralisation des variables.
- templates/ : Génération dynamique du fichier .env via Jinja2.
- playbook.yml : Automatisation complète du déploiement.

---

## 3. CI/CD (Intégration et Déploiement Continu)

Un pipeline GitHub Actions a été configuré pour garantir la qualité et automatiser les validations :
1. Compilation Backend (Maven) et Frontend (Angular).
2. Vérification des Dockerfiles.
3. Smoke Test : Lancement complet via Docker Compose et test de disponibilité via curl sur l'API.

---

## 4. Chaos Engineering (Pumba)

Des tests de résilience ont été réalisés pour garantir la haute disponibilité :
- Test 1 : Crash (Auto-Healing). Arrêt forcé du backend et redémarrage automatique via Docker.
- Test 2 : Latence (Stress Test). Injection d'un délai de 3000ms via Pumba pour tester la stabilité sous charge dégradée.

---

## Objectifs DevOps atteints
- Automatisation complète du déploiement (IaC).
- Standardisation des environnements via Docker.
- Gestion propre des configurations (.env + Ansible).
- Pipeline CI/CD fonctionnel avec Smoke Test.
- Résilience testée et validée par le Chaos Engineering.

## Choix techniques
- Docker & Compose : Standardisation et isolation.
- Ansible : Automatisation et gestion de configuration.
- CI/CD : Validation continue du projet.
- Chaos Engineering : Test de robustesse face aux pannes.

## Monitoring (Uptime Kuma)
Nous avons intégré Uptime Kuma pour surveiller la disponibilité du système en temps réel. Le tableau de bord (port 3001) permet de visualiser graphiquement l'impact des tests de chaos.

## Conclusion
Ce projet illustre une transformation complète vers une approche DevOps moderne, alliant automatisation, reproductibilité et robustesse.
