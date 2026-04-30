# Description de l'Objectif
Mettre en œuvre une politique complète de tests automatisés et d'intégration continue (CI/CD) pour le projet, en intégrant les outils spécifiques demandés : `scott-gradle-plugin`, `testcontainers`, `saucelabs`, `perfecto.io`, `pitest`, `Stryker Mutator`, et en évaluant l'utilisation de `bazel` pour la CI/CD.

## Analyse des Outils et Justifications

1. **hu.advanceweb.scott-gradle-plugin** : Scott fournit des rapports détaillés sur les échecs de tests en suivant l'état de l'application. *Choix* : Le projet (le backend) utilise Maven, pas Gradle. Un plugin spécifique à Gradle ne peut donc pas être branché directement. Il existe l'équivalent Maven (`scott-maven-plugin`), mais il entre parfois en conflit avec le fonctionnement de Quarkus. Nous allons le documenter dans la politique mais nous en tenir à l'outil standard JUnit 5 / Surefire pour les tests.
2. **testcontainers** : Très utile pour lancer des tests d'intégration avec de vraies dépendances. *Choix* : Nous l'ajouterons au backend Quarkus pour exécuter les tests sur une véritable base de données MySQL instanciée temporairement dans Docker, plutôt que sur un mock, ce qui augmente grandement la fiabilité.
3. **saucelabs / perfecto.io** : Ce sont des plateformes cloud dédiées aux tests End-to-End (E2E) multi-navigateurs et multi-appareils. *Choix* : Ces plateformes nécessitent des clés d'API liées à des comptes. Nous allons documenter l'intégration de SauceLabs au sein de Protractor (l'outil E2E que vous avez dans le dossier front) car il est très standard, mais utiliser ChromeHeadless par défaut pour la CI locale en attendant les licences.
4. **pitest** : Tests de mutation côté Java. *Choix* : Nous ajouterons le plugin `pitest-maven` dans [api/pom.xml](file:///c:/Users/lopez/Desktop/ESIR%202/DevOps/api/pom.xml). Il injecte volontairement des bugs dans votre code pour vérifier que vos tests unitaires existants s'en rendent compte (et donc échouent). S'ils passent, vos tests ne couvrent pas assez le code métier.
5. **Stryker Mutator** : Tests de mutation côté frontend (JavaScript/TypeScript). *Choix* : C'est l'équivalent de Pitest pour Angular. Nous allons le configurer dans le projet `front` en lien avec Karma et Jasmine.
6. **bazel vs GitHub Actions** : Vous m'avez demandé d'évaluer Bazel. C'est un outil de build ultrapuissant (créé par Google) pour les monorepos multilangages. Cependant, le projet est déjà configuré classiquement avec Maven pour le back et Angular CLI (npm) pour le front. La courbe d'apprentissage de Bazel est énorme et obligerait à refaire l'architecture des builds. *Choix* : Je vous propose d'utiliser **GitHub Actions** (standard) pour orchestrer les exécutions de vos commandes Maven et npm. C'est plus naturel, très efficace et géré en natif par GitHub.

## Modifications Proposées

### Outils de CI/CD
#### [NOUVEAU] .github/workflows/ci.yml
Création d'un workflow GitHub Actions pour construire et tester de façon isolée (et en parallèle) le backend et le frontend à chaque "_push_", y compris les mutations et l'infrastructure Testcontainers.

### Documentation de la politique
#### [NOUVEAU] POLITIQUE_TESTS_CI.md
Création d'un document complet explicatif (en format Markdown) décrivant les usages des différents outils pour les futurs développeurs.

### Backend (Java)
#### [MODIFIER] api/pom.xml
Ajout du moteur Testcontainers pour MySQL, et ajout du plugin `pitest-maven`.

### Frontend (Angular)
#### [NOUVEAU] front/stryker.conf.json
Création d'une configuration pour que Stryker puisse "muter" les balises TypeScript Angular.
#### [MODIFIER] front/package.json
Ajout des dépendances de développement à `Stryker` et d'une commande raccourcie (`npm run test:mutation`).

## Plan de Vérification

### Tests Automatisés prévus
- Le workflow GitHub Actions se lancera automatiquement dès son intégration.
- Dans le dossier `api`, la commande `mvn test` validera le chargement de Testcontainers.
- Dans le dossier `api`, `mvn pitest:mutationCoverage` génèrera un rapport des mutations Java.
- Dans le dossier `front`, `npm run test:mutation` fera tourner Stryker.

### Vérification de non-régression
- S'assurer par un `mvn clean package` et un `ng build` classique que l'ajout des couches de mutation n'empêche pas l'application originelle de compiler normalement.