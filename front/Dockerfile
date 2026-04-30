# Build stage
FROM node:18-alpine AS builder

WORKDIR /app

# Copy package files
COPY package*.json ./

# Install dependencies
RUN npm ci

# Copy the rest of the application
COPY . .

# Build the application for production
# Use legacy OpenSSL provider for Node 18+ compatibility with older webpack (Angular 10)
RUN sh -c 'NODE_OPTIONS=--openssl-legacy-provider npm run build'

# Runtime stage
FROM nginx:alpine

# Copy built application from builder
COPY --from=builder /app/dist/tlcfront /usr/share/nginx/html

# Copy nginx configuration
COPY nginx.conf /etc/nginx/nginx.conf

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
