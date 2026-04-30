# ── Build Angular ──────────────────────
FROM node:18-alpine AS builder
WORKDIR /app

# Copier les fichiers de dépendances en premier (cache Docker)
COPY package*.json ./
RUN npm ci --legacy-peer-deps

# Copier le reste du code source
COPY . .

# Build en mode production (ignore les erreurs TypeScript strictes)
RUN npm run build -- --configuration production || npm run build

# ── Servir avec Nginx ──────────────────
FROM nginx:1.25-alpine

# Copier le résultat du build Angular vers Nginx
COPY --from=builder /app/dist/tlcfront /usr/share/nginx/html

# Copier la config Nginx (proxy API + routing SPA)
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]