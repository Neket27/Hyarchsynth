FROM nginx:1.25-alpine

# Устанавливаем curl для health checks
RUN apk add --no-cache curl

# Копируем конфигурацию
COPY nginx.conf /etc/nginx/nginx.conf

# Создаём директорию для логов
RUN mkdir -p /var/log/nginx && \
    chown -R nginx:nginx /var/log/nginx && \
    chmod -R 755 /var/log/nginx \


# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=5s --retries=3 \
    CMD nginx -t || exit 1

EXPOSE 80 443

CMD ["nginx", "-g", "daemon off;"]