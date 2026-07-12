FROM node:20-alpine AS build
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm ci
COPY . .
# 프록시(nginx)를 거치도록 상대 경로 사용
ARG VITE_PORTONE_STORE_ID=""
ARG VITE_PORTONE_CHANNEL_KEY=""
ENV VITE_BACKEND_URL=""
ENV VITE_OAUTH2_URI="/oauth2/authorization/"
ENV VITE_PORTONE_STORE_ID=${VITE_PORTONE_STORE_ID}
ENV VITE_PORTONE_CHANNEL_KEY=${VITE_PORTONE_CHANNEL_KEY}
RUN npm run build

FROM nginx:alpine
COPY --from=build /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
