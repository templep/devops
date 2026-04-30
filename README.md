# Compte Rendu — Politique de Tests & CI/CD

### Membre du groupe
- KACOU Mandodja Abel Romaric
- KOUAKOU Yao Lopez
- KOUAME Amoin Grâce Audrey

## Sommaire

1. [Objectif du TP](#2-objectif-du-tp)
2. [Analyse des outils demandés](#3-analyse-des-outils-demandés)
3. [Ce qui a été implémenté](#4-ce-qui-a-été-implémenté)
4. [Problèmes rencontrés et solutions](#5-problèmes-rencontrés-et-solutions)
5. [Lancer les tests localement](#7-lancer-les-tests-localement)

---

## 1. Objectif du TP

Mettre en œuvre une **politique complète de tests automatisés et de CI/CD** en intégrant les outils suivants :

| Outil demandé | Domaine |
|---|---|
| `hu.advanceweb.scott-gradle-plugin` | Rapports d'échec de tests enrichis |
| `testcontainers` | Tests d'intégration avec vraie base de données |
| `saucelabs` / `perfecto.io` | Tests E2E multi-navigateurs cloud |
| `pitest` | Tests de mutation Java |
| `Stryker Mutator` | Tests de mutation TypeScript/Angular |
| `bazel` (évaluation) | Outil de build alternatif |

---

## 2. Analyse des outils demandés

### scott-gradle-plugin
Scott enrichit les rapports d'échec JUnit en affichant l'état des variables locales au moment de l'échec.  
**Problème** : le backend utilise **Maven**, pas Gradle. La variante `scott-maven-plugin` entre en conflit avec le mécanisme de classloader de Quarkus (chargement d'agent Java incompatible avec `quarkus-maven-plugin`).  
**Décision** : il est documenté dans [POLITIQUE_TESTS_CI.md](POLITIQUE_TESTS_CI.md), non intégré. Les rapports Surefire (JUnit 5) sont suffisants.

### testcontainers
**Décision** : nous l'avons intégré. Il permet de lancer un vrai conteneur MySQL pendant les tests sans infrastructure externe. De plus, il est bien supporté par Quarkus via `QuarkusTestResourceLifecycleManager`.

### saucelabs / perfecto.io
**Problème** : ces plateformes nécessitent des comptes et des clés d'API payantes.  
**Décision** : l'intégration a été documentée dans [POLITIQUE_TESTS_CI.md](POLITIQUE_TESTS_CI.md) avec la configuration Protractor prête à l'emploi. Les tests E2E utilisent `ChromeHeadless` par défaut en attendant les licences.

### pitest
**Décision** : nous l'avons intégré via `pitest-maven` + `pitest-junit5-plugin` dans `api/pom.xml`.

### Stryker Mutator
**Décision** : Egalement intégré via `@stryker-mutator/core` + `@stryker-mutator/karma-runner` dans `front/`.

### bazel
**Décision** : non adopté. La migration vers Bazel obligerait à réécrire tous les fichiers de build (`BUILD.bazel`) pour Maven et Angular CLI. Courbe d'apprentissage élevée sans bénéfice proportionnel pour ce monorepo. **GitHub Actions** remplit le même rôle d'orchestration CI/CD nativement.

---

## 3. Ce qui a été implémenté

### `.github/workflows/ci.yml` — Pipeline CI/CD
Workflow GitHub Actions déclenché à chaque `push` et `pull_request` sur `main`. Deux jobs **parallèles** :

- **Job `api`** : `mvn verify` (tests + SpotBugs) → `mvn pitest:mutationCoverage` → upload rapport
- **Job `front`** : `npm ci` → build production → `ng test` ChromeHeadless → Stryker → upload rapport

### `api/pom.xml` — Backend
- Ajout de `testcontainers:mysql` et `testcontainers:junit-jupiter` (scope `test`)
- Ajout du plugin `pitest-maven` 1.15.3 + `pitest-junit5-plugin` 1.2.1
- Configuration Pitest avec exclusion des tests `*IT` (voir section 5)

### `api/src/test/java/fr/istic/tlc/MySQLTestResource.java`
Implémentation de `QuarkusTestResourceLifecycleManager` qui :
1. Démarre un conteneur `mysql:8.0` via Testcontainers
2. Injecte dynamiquement l'URL JDBC, le username et le password dans la configuration Quarkus
3. Configure Hibernate en `drop-and-create` pour les tests

### `api/src/test/java/fr/istic/tlc/PollRepositoryIT.java`
Test d'intégration `@QuarkusTest` + `@QuarkusTestResource(MySQLTestResource.class)` couvrant :
- `persistAndFindBySlug_shouldWork` — persistance et recherche par slug
- `persistAndFindByAdminSlug_shouldWork` — recherche par slug admin
- `count_shouldIncrementAfterPersist` — comptage après insertion

### `front/stryker.config.json`
Configuration Stryker pour Angular :
- Runner : Karma (réutilise la suite Jasmine existante)
- Cible : `src/app/**/*.ts` (hors `.spec.ts`, `.module.ts`)
- Checker TypeScript activé
- Rapport HTML généré dans `reports/mutation/`

### `front/tsconfig.stryker.json`
Configuration TypeScript dédiée à Stryker (désactive `strictNullChecks` pour la compatibilité avec les mutations générées).

### `front/package.json` — Scripts ajoutés
```json
"test:ci": "ng test --watch=false --browsers=ChromeHeadless",
"test:mutation": "stryker run"
```

---

## 4. Problèmes rencontrés et solutions

### Problème 1 — Pitest échoue avec `Tests failing without mutation`

**Contexte** : lors du premier lancement de `mvn pitest:mutationCoverage`, Pitest retournait :

```
SEVERE : Tests failing without mutation:
fr.istic.tlc.PollRepositoryIT#count_shouldIncrementAfterPersist()
BUILD FAILURE — Mutation testing requires a green suite.
```

**Cause** : Pitest exécute les tests dans son propre classloader, en dehors du cycle de vie Quarkus complet. `PollRepositoryIT` a besoin de Docker via Testcontainers et du contexte CDI Quarkus — deux choses que Pitest ne peut pas fournir.

**Solution** : exclusion des classes `*IT` du scope de Pitest dans `api/pom.xml` :

```xml
<excludedTestClasses>
  <param>fr.istic.tlc.*IT</param>
</excludedTestClasses>
```

Les tests d'intégration continuent de s'exécuter normalement via `mvn verify` (Surefire + Failsafe), seul Pitest les ignore.

---

### Problème 2 — scott-maven-plugin incompatible avec Quarkus

**Contexte** : tentative d'intégration de `scott-maven-plugin` pour des rapports d'échec enrichis.

**Cause** : Scott fonctionne en attachant un agent Java (`-javaagent`) au démarrage de la JVM de test. Quarkus utilise son propre classloader d'isolation (`QuarkusClassLoader`) qui entre en conflit avec l'instrumentation bytecode de Scott.

**Solution** : il n'a pas été intégré. Documenté dans [POLITIQUE_TESTS_CI.md](POLITIQUE_TESTS_CI.md) pour une future intégration sur un projet Maven pur (hors Quarkus).

---

### Problème 3 — SauceLabs / Perfecto.io sans licences

**Contexte** : intégration impossible sans compte actif et clés d'API.

**Solution** : configuration complète documentée dans [POLITIQUE_TESTS_CI.md](POLITIQUE_TESTS_CI.md) avec le snippet Protractor prêt à l'emploi et le job GitHub Actions conditionnel. Les tests E2E utilisent `ChromeHeadless` par défaut.

## 5. Lancer les tests localement

> **Prérequis** : Java 17+, Maven, Node 20+, Docker en cours d'exécution.

### Backend

```bash
cd api

# Tests unitaires + tests d'intégration Testcontainers + SpotBugs
mvn clean verify

# Tests de mutation Java (Pitest)
mvn pitest:mutationCoverage
# → Rapport : api/target/pit-reports/index.html
```

### Frontend

```bash
cd front

# Installation des dépendances
npm ci

# Tests unitaires (mode CI, sans interface)
npm run test:ci

# Tests de mutation TypeScript (Stryker)
npm run test:mutation
# → Rapport : front/reports/mutation/mutation.html
```
