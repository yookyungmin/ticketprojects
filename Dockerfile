# Multi-stage build for optimized production image
FROM openjdk:17-jdk-slim as builder

# Set working directory
WORKDIR /app

# Copy gradle wrapper and configuration
COPY gradlew .
COPY gradle gradle
COPY build.gradle .

# Download dependencies
RUN chmod +x ./gradlew
RUN ./gradlew dependencies || true

# Copy source code
COPY src ./src

# Build the application
RUN ./gradlew clean build -x test --no-daemon

# Production stage
FROM openjdk:17-jre-slim

# Install necessary packages
RUN apt-get update && apt-get install -y \
    curl \
    && rm -rf /var/lib/apt/lists/*

# Create app directory and user
WORKDIR /app
RUN addgroup --system spring && adduser --system spring --ingroup spring

# Copy the built jar from builder stage
COPY --from=builder /app/build/libs/*.jar app.jar
COPY deploy/application-prod.yml /app/config/application-prod.yml

# Change ownership to spring user
RUN chown spring:spring app.jar
USER spring

# Expose application port
EXPOSE 8282

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:8282/api/performances || exit 1

# JVM options for production
ENV JAVA_OPTS="-Xms512m -Xmx1024m -XX:+UseG1GC -XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"

# Run the application
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar --spring.config.additional-location=file:/app/config/"]
