# Fix: webpack-dev-middleware Range Headers Error

## Problème

**Erreur**: `Cannot read properties of undefined (reading 'range')` lors de l'exécution de `npm test`

```
UnhandledRejection: Cannot read properties of undefined (reading 'range')
TypeError: Cannot read properties of undefined (reading 'range')
    at handleRangeHeaders (/...webpack-dev-middleware/lib/util.js:131:21)
```

## Cause

Ce bug existe dans **webpack-dev-middleware v3.7.2** (dépendance de @angular-devkit/build-angular v0.1001.7). La fonction `handleRangeHeaders` accède à `req.headers` sans vérifier si `req` ou `req.headers` existent.

## Solution

Un script postinstall (`fix-webpack-dev-middleware.js`) qui s'exécute automatiquement après `npm install` patch le fichier affected en ajoutant les vérifications de sécurité nécessaires :

**Avant:**
```javascript
if (req.headers.range) {
```

**Après:**
```javascript
if (req && req.headers && req.headers.range) {
```

## Utilisation

Simplement exécuter :
```bash
npm install
```

Le script postinstall s'exécutera automatiquement et appliquera le correctif si nécessaire.

## Fichiers modifiés

- `package.json` - Ajout du script `postinstall`
- `fix-webpack-dev-middleware.js` - Script de correction automatique

## Références

- Issue:  Karma/webpack-dev-middleware incompatibility with certain HTTP requests
- Affecte: `@angular-devkit/build-angular@0.1001.7` avec `webpack-dev-middleware@3.7.2`
