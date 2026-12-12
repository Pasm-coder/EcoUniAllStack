# syntax=docker/dockerfile:1

# ---------- Etapa 1: compilar Angular ----------
FROM node:22-alpine AS build
WORKDIR /app

COPY package.json package-lock.json ./
RUN npm ci

COPY . .

# URL del API que usará el navegador. Se puede cambiar con --build-arg.
ARG API_URL=/unimin/api

# Sobrescribe los environment SOLO dentro de la imagen de compilación.
RUN for f in src/environments/*.ts; do \
      printf "export const environment = {\n  production: true,\n  apiUrl: '%s'\n};\n" "$API_URL" > "$f"; \
    done

RUN npm run build

# Deja los archivos estáticos en /site, sin importar cómo se llame el proyecto
# ni si Angular los dejó en dist/<nombre> o en dist/<nombre>/browser.
RUN set -e; \
    dir="$(ls -d dist/*/browser 2>/dev/null || ls -d dist/*)"; \
    mkdir -p /site; \
    cp -r "$dir"/. /site/; \
    if [ ! -f /site/index.html ] && [ -f /site/index.csr.html ]; then \
      cp /site/index.csr.html /site/index.html; \
    fi

# ---------- Etapa 2: servir con nginx ----------
FROM nginx:1.27-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /site /usr/share/nginx/html
EXPOSE 80