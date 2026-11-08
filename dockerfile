# =========================================================
# BUILD STAGE
# =========================================================
FROM maven:3.9.9-eclipse-temurin-21 AS builder

WORKDIR /app

# Copy the complete multi-module project
COPY . .

# Build crm-application and all required modules
RUN mvn clean package -pl crm-application -am -DskipTests


# =========================================================
# RUNTIME STAGE
# =========================================================
FROM eclipse-temurin:21-jre

WORKDIR /app

# Copy the executable Spring Boot JAR
COPY --from=builder /app/crm-application/target/*.jar app.jar

# Set environment variables
ENV SPRING_PROFILES_ACTIVE=prod

# Spring Boot port
EXPOSE 8080

# Start application
ENTRYPOINT ["java", "-jar", "app.jar"]