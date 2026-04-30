## Étapes pour configurer SonarQube avec le projet Maven

### 1. Démarrer l’environnement Docker

Il faut lancer les services :

```
docker compose up -d
```

Cela démarre notamment :

- SonarQube
- la base de données
- les services du projet

---

### 2. Accéder à SonarQube

Si le SonarQube est bien démarré, il faut manuellement ouvrir dans le navigateur :

[http://localhost:9000](http://localhost:9000)

---

### 3. Connexion initiale

- Identifiant par défaut : admin
- Mot de passe par défaut : admin

Lors de la première connexion, il est obligatoire de changer le mot de passe.

Dans notre cas :

- Nouveau mot de passe : DevopsS82026!

---

### 4. Générer un token d’accès

Dans SonarQube :

- Il faut aller dans My Account, puis dans Security
- Il faut donner un nom au token (dans notre cas : DevOps), selectionner le type de token (dans notre cas : User Token) et la durée de validité (dans notre cas : 30 jours) et cliquer sur Generate

Nous avons obtenu le token suivant :
squ_9ed49ef1d3c80b33d62bfbdc5eee986e625a7fd7

---

### 5. Commande pour lancer l’analyse du projet avec Maven et envoyer les résultats à SonarQube :

```
./mvnw clean verify org.sonarsource.scanner.maven:sonar-maven-plugin:5.5.0.6356:sonar \
  -Dsonar.host.url=http://localhost:9000 \
  -Dsonar.token=squ_9ed49ef1d3c80b33d62bfbdc5eee986e625a7fd7
```

---

### 6. Consulter les résultats

Après exécution :
A l'exécution de la commande, il nous fournit une URL pour consulter les résultats de l'analyse. Dans notre cas : http://localhost:9000/dashboard?id=fr.istic%3AtlcdemoApp

Les résultats sont également accessibles manuellement via le tableau de bord de SonarQube, en cliquant sur le projet correspondant
