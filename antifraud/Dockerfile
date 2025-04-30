# Stage 1: Build
FROM maven:3.9.9-eclipse-temurin-17-alpine AS builder

WORKDIR /p_ss_bank_518

# Копируем только необходимые файлы
COPY pom.xml ./pom.xml
COPY antifraud/pom.xml ./antifraud/pom.xml
COPY antifraud/src ./antifraud/src

# Собираем модуль
RUN mvn -f antifraud/pom.xml clean package

# Stage 2: Run
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app
COPY --from=builder /p_ss_bank_518/antifraud/target/*.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]