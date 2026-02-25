# ============================================
# BUILD STAGE
# ============================================
FROM maven:4.0.0-rc-4-amazoncorretto-25-debian AS builder

WORKDIR /build

# Копируем pom.xml для кэширования зависимостей
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Копируем исходный код
COPY src ./src

# Собираем приложение
RUN mvn clean package -DskipTests -B

# ============================================
# RUNTIME STAGE
# ============================================
FROM eclipse-temurin:25-alpine

WORKDIR /app

# Создаём пользователя для безопасности
RUN addgroup -g 1001 -S appgroup && \
    adduser -u 1001 -S appuser -G appgroup

# Устанавливаем curl для health checks
RUN apk add --no-cache curl

# Копируем jar из builder
COPY --from=builder /build/target/*.jar app.jar

# Создаём директорию для логов
RUN mkdir -p /var/log/requirement-service && \
    chown -R appuser:appgroup /var/log/requirement-service && \
    chown -R appuser:appgroup /app

# Переключаемся на не-root пользователя
USER appuser

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:8080/actuator/health || exit 1

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]