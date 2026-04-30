# Politique de Tests et Intégration Continue (CI/CD)

---

## Sommaire

1. [Vue d'ensemble de l'architecture](#1-vue-densemble-de-larchitecture)
2. [Outils de tests et justifications](#2-outils-de-tests-et-justifications)
3. [Backend Java (Quarkus) — Détails](#3-backend-java-quarkus--détails)
4. [Frontend Angular — Détails](#4-frontend-angular--détails)
5. [Pipeline CI/CD GitHub Actions](#5-pipeline-cicd-github-actions)
6. [Commandes locales rapides](#6-commandes-locales-rapides)
7. [Intégration SauceLabs / Perfecto.io (future)](#7-intégration-saucelabs--perfectoio-future)

---

## 1. Vue d'ensemble de l'architecture

Le projet est un monorepo composé de deux modules indépendants :

| Module | Technologie | Outil de build |
|---|---|---|
| `api/` | Java 17, Quarkus 3.7, MySQL | Maven |
| `front/` | Angular 16, TypeScript | Angular CLI / npm |

Chaque module dispose de sa propre suite de tests et est testé en parallèle dans le pipeline CI.

```
push / pull_request
       │
       ├─── Job: api  ──────────────────────────────────────┐
       │     ├── mvn verify (unit tests + SpotBugs)         │
       │     └── mvn pitest:mutationCoverage                 │ artifact: pitest-report
       │                                                     │
       └─── Job: front ─────────────────────────────────────┘
             ├── npm ci
             ├── ng build --configuration production
             ├── ng test --watch=false --browsers=ChromeHeadless
             └── stryker run                              artifact: stryker-report
```

---

## 2. Outils de tests et justifications

### 2.1 hu.advanceweb.scott-gradle-plugin

**Rôle** : Scott enrichit les rapports d'échec de tests JUnit en affichant l'état des variables locales au moment de l'échec, sans modifier le code de test.

**Décision** : Le backend utilise **Maven**, pas Gradle. Scott possède une variante Maven (`scott-maven-plugin`) mais elle entre en conflit avec le mécanisme de classloader de Quarkus. Ce plugin est donc **documenté ici uniquement**. Les rapports d'échec sont fournis par Surefire (JUnit 5) et sont suffisamment détaillés.

> Pour un projet Maven pur (hors Quarkus), l'intégration se ferait ainsi :
> ```xml
> <plugin>
>   <groupId>hu.advanceweb</groupId>
>   <artifactId>scott-maven-plugin</artifactId>
>   <version>4.2.0</version>
>   <executions><execution><goals><goal>prepare-agent</goal></goals></execution></executions>
> </plugin>
> ```

---

### 2.2 Testcontainers

**Rôle** : Lancer de vraies dépendances externes (MySQL, Redis, Kafka…) dans des conteneurs Docker éphémères pendant les tests, sans mock ni base de données partagée.

**Implémentation** :
- Dépendances ajoutées dans `api/pom.xml` (`testcontainers:mysql`, `testcontainers:junit-jupiter`).
- `MySQLTestResource.java` : implémente `QuarkusTestResourceLifecycleManager`. Démarre un conteneur `mysql:8.0` et injecte dynamiquement l'URL JDBC dans la configuration Quarkus avant le démarrage des tests.
- `PollRepositoryIT.java` : test d'intégration annoté `@QuarkusTest @QuarkusTestResource(MySQLTestResource.class)` qui valide la persistance et les requêtes sur la vraie base.

**Exécution locale** :
```bash
cd api
mvn test   # exécute les tests unitaires ET les tests d'intégration Testcontainers
```
> Docker doit être en cours d'exécution sur la machine.

---

### 2.3 Pitest — Tests de mutation (Java)

**Rôle** : Pitest injecte automatiquement des mutations (bugs volontaires) dans le bytecode Java puis vérifie que la suite de tests existante les détecte. Un mutant "survivant" révèle une zone non couverte par les tests.

**Implémentation** :
- Plugin `pitest-maven` + `pitest-junit5-plugin` configurés dans `api/pom.xml`.
- Cible : toutes les classes `fr.istic.*`.

**Exécution locale** :
```bash
cd api
mvn pitest:mutationCoverage
# Rapport HTML → api/target/pit-reports/index.html
```

**Lecture du rapport** :
- **Mutation score** : % de mutants tués. Viser > 60 %.
- **Survived** : mutants non détectés → écrire des tests qui échouent sur ces cas.
- **No coverage** : code non exécuté du tout par les tests.

---

### 2.4 Stryker Mutator — Tests de mutation (TypeScript/Angular)

**Rôle** : Équivalent de Pitest pour le frontend Angular. Stryker modifie le code TypeScript (inversions de conditions, suppression d'instructions…) et vérifie que Karma/Jasmine détecte ces mutations.

**Implémentation** :
- Configuration dans `front/stryker.config.json`.
- Dépendances `@stryker-mutator/core`, `@stryker-mutator/karma-runner`, `@stryker-mutator/typescript-checker` dans `devDependencies` de `front/package.json`.
- Fichier `front/tsconfig.stryker.json` : configuration TypeScript adaptée pour Stryker (désactive `strictNullChecks` pour une meilleure compatibilité avec les mutations).

**Exécution locale** :
```bash
cd front
npm run test:mutation
# Rapport HTML → front/reports/mutation/mutation.html
```

**Lecture du rapport** : similaire à Pitest — chercher les mutants "Survived" et renforcer les assertions dans les fichiers `.spec.ts` correspondants.

---

### 2.5 Bazel (évaluation)

**Rôle** : Outil de build Google conçu pour les monorepos multilangages (Java, TypeScript, Go, Python…), avec cache distant et exécution parallèle avancée.

**Décision** : Non adopté pour ce projet. Le projet utilise déjà Maven (back) et Angular CLI/npm (front). La migration vers Bazel implique de réécrire l'intégralité des fichiers de build (`BUILD.bazel`) et présente une courbe d'apprentissage très élevée sans bénéfice proportionnel pour un monorepo de cette taille. **GitHub Actions** remplit le même rôle d'orchestration CI/CD de façon native et sans friction.

---

### 2.6 SauceLabs / Perfecto.io

Voir section [7](#7-intégration-saucelabs--perfectoio-future).

---

## 3. Backend Java (Quarkus) — Détails

### Structure des tests

```
api/src/test/java/fr/istic/tlc/
├── domain/
│   ├── ChoiceTest.java         # Tests unitaires purs (sans DB)
│   └── PollTest.java           # Tests unitaires purs (sans DB)
├── services/
│   └── UtilsTest.java          # Tests unitaires purs (sans DB)
├── MySQLTestResource.java      # Testcontainers lifecycle manager
└── PollRepositoryIT.java       # Tests d'intégration (avec MySQL réel)
```

### Convention de nommage

| Suffixe | Type | Dépendances externes |
|---|---|---|
| `*Test.java` | Unitaire | Aucune |
| `*IT.java` | Intégration | MySQL via Testcontainers |

### Commandes Maven disponibles

```bash
mvn test                        # Tests unitaires + intégration
mvn verify                      # Tests + SpotBugs (analyse statique)
mvn pitest:mutationCoverage     # Tests de mutation
mvn spotbugs:gui                # Interface graphique SpotBugs (local)
```

---

## 4. Frontend Angular — Détails

### Structure des tests

Les fichiers `.spec.ts` sont colocalisés avec leurs composants/services :

```
front/src/app/
├── app.component.spec.ts
├── dateago.pipe.spec.ts
├── poll-service.service.spec.ts
├── selecteddate4user-pipe.pipe.spec.ts
├── username-pipe.pipe.spec.ts
└── ...
```

### Commandes npm disponibles

```bash
npm test                        # Tests Karma en mode watch (développement)
npm run test:ci                 # Tests Karma ChromeHeadless (CI / sans interface)
npm run test:mutation           # Mutation tests Stryker
npm run build                   # Build de développement
npm run build -- --configuration production  # Build de production
```

### Configuration Stryker (`front/stryker.config.json`)

| Paramètre | Valeur | Explication |
|---|---|---|
| `testRunner` | `karma` | Utilise la suite de tests Karma/Jasmine existante |
| `mutate` | `src/app/**/*.ts` | Cible les fichiers métier uniquement |
| `checkers` | `typescript` | Vérifie que les mutations compilent avant de les exécuter |
| `concurrency` | `2` | 2 workers en parallèle (limite mémoire CI) |
| `timeoutMS` | `10000` | Timeout par mutant |

---

## 5. Pipeline CI/CD GitHub Actions

Fichier : `.github/workflows/ci.yml`

### Déclencheurs

- **push** sur `main`
- **pull_request** vers `main`

### Jobs parallèles

#### Job `api` — Backend

1. Checkout du code
2. Installation JDK 17 (Temurin) avec cache Maven
3. `mvn -B verify` : compilation + tests unitaires + intégration + SpotBugs
4. `mvn -B pitest:mutationCoverage` : rapport de mutations
5. Upload du rapport Pitest en artefact

#### Job `front` — Frontend

1. Checkout du code
2. Installation Node.js 20 avec cache npm
3. `npm ci` : installation des dépendances reproductible
4. `npm run build -- --configuration production` : vérification du build
5. `npm run test:ci` : tests unitaires ChromeHeadless
6. `npm run test:mutation` : tests de mutation Stryker
7. Upload du rapport Stryker en artefact

### Artefacts produits

| Artefact | Chemin | Contenu |
|---|---|---|
| `pitest-report` | `api/target/pit-reports/` | Rapport HTML mutations Java |
| `stryker-report` | `front/reports/mutation/` | Rapport HTML mutations TypeScript |

---

## 6. Commandes locales rapides

### Tout tester en local (backend)
```bash
# Prérequis : Docker en cours d'exécution
cd api
mvn clean verify
mvn pitest:mutationCoverage
```

### Tout tester en local (frontend)
```bash
cd front
npm ci
npm run test:ci
npm run test:mutation
```

### Vérification de non-régression (build complet)
```bash
cd api && mvn clean package -DskipTests
cd ../front && npm run build -- --configuration production
```

---

## 7. Intégration SauceLabs / Perfecto.io (future)

SauceLabs et Perfecto.io sont des plateformes cloud de tests E2E multi-navigateurs et multi-appareils. Elles permettent de lancer les tests Protractor/WebDriver sur des dizaines de combinaisons OS/navigateur/version sans gérer d'infrastructure locale.

### Prérequis

- Un compte SauceLabs (https://saucelabs.com) ou Perfecto.io actif
- Les variables d'environnement `SAUCE_USERNAME` et `SAUCE_ACCESS_KEY` (ou équivalent Perfecto)

### Intégration SauceLabs dans Protractor (`front/e2e/protractor.conf.js`)

Pour activer SauceLabs, remplacer la configuration du `directConnect` par :

```javascript
sauceUser: process.env.SAUCE_USERNAME,
sauceKey: process.env.SAUCE_ACCESS_KEY,
multiCapabilities: [
  {
    browserName: 'chrome',
    platform: 'Windows 10',
    version: 'latest',
    name: 'Doodle E2E - Chrome/Win10'
  },
  {
    browserName: 'firefox',
    platform: 'macOS 12',
    version: 'latest',
    name: 'Doodle E2E - Firefox/Mac'
  }
]
```

### Intégration dans GitHub Actions

Ajouter un job `e2e` dans `.github/workflows/ci.yml` :

```yaml
e2e:
  name: E2E Tests (SauceLabs)
  runs-on: ubuntu-latest
  needs: [front]
  if: github.ref == 'refs/heads/main'
  env:
    SAUCE_USERNAME: ${{ secrets.SAUCE_USERNAME }}
    SAUCE_ACCESS_KEY: ${{ secrets.SAUCE_ACCESS_KEY }}
  steps:
    - uses: actions/checkout@v4
    - uses: actions/setup-node@v4
      with:
        node-version: '20'
    - run: npm ci
      working-directory: front
    - run: npm run e2e
      working-directory: front
```

> Les secrets `SAUCE_USERNAME` et `SAUCE_ACCESS_KEY` doivent être ajoutés dans **Settings → Secrets and variables → Actions** du dépôt GitHub.

### En attendant les licences

Par défaut, les tests E2E utilisent `ChromeHeadless` en local via Protractor. Le job SauceLabs est conditionné à `if: github.ref == 'refs/heads/main'` pour n'être exécuté que sur la branche principale une fois les licences disponibles.
