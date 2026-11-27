# syntax=docker/dockerfile:1

FROM node:22-alpine AS build
WORKDIR /app

COPY package.json package-lock.json ./
RUN npm ci
COPY index.html vite.config.js ./
COPY src ./src
COPY public ./public
ARG VITE_BACKEND_URL=https://wordthinker.longthink.cloud
RUN npm run build

FROM nginx:stable-alpine AS runtime
COPY <<'EOF' /etc/nginx/conf.d/default.conf
server {
    listen 80;
    server_name wordthinker.longthink.cloud;

    location ^~ /.well-known/acme-challenge/ {
        root /var/www/certbot;
    }

    location / {
        return 301 https://$host$request_uri;
    }
}

server {
    listen 443 ssl;
    server_name wordthinker.longthink.cloud;

    ssl_certificate /etc/letsencrypt/live/wordthinker.longthink.cloud/fullchain.pem;
    ssl_certificate_key /etc/letsencrypt/live/wordthinker.longthink.cloud/privkey.pem;

    ssl_protocols TLSv1.2 TLSv1.3;

    root /usr/share/nginx/html;
    index index.html;

    location / {
        try_files $uri $uri/ /index.html;
    }

    location ~ ^/(api/|oauth2/|login/oauth2/) {
        proxy_pass http://10.0.6.94:8080;

        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
EOF
COPY --from=build /app/dist /usr/share/nginx/html
EXPOSE 80 443
