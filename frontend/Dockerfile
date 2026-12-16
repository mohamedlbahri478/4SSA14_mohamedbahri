# ===== Etape 1 : build Angular =====
FROM node:20-alpine AS build
WORKDIR /app
COPY package*.json ./
RUN npm install --no-audit --no-fund
COPY . .
RUN npm run build

# ===== Etape 2 : servir avec nginx =====
FROM nginx:alpine
LABEL maintainer="Bahri Mohamed"
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist/gestion-produits-front/browser /usr/share/nginx/html
EXPOSE 80
