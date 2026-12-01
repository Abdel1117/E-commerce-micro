# syntax=docker/dockerfile:1

# ---------- Stage 1: build the static React app ----------
FROM node:22-alpine AS build
WORKDIR /app
# Install dependencies first (cached layer while package*.json don't change).
COPY package.json package-lock.json ./
RUN npm ci
COPY . .
RUN npm run build

# ---------- Stage 2: nginx serves the static files and proxies /api ----------
FROM nginx:stable-alpine
COPY --from=build /app/dist /usr/share/nginx/html
# The nginx config (SPA fallback + /api routing) is mounted by docker-compose from ./nginx/nginx.conf,
# so you can edit it and run `docker compose restart nginx` without rebuilding.
EXPOSE 80
