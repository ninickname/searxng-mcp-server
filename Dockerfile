# Stage 1: Build with Maven
FROM maven:3.9.8-eclipse-temurin-21 AS builder

# Set working directory
WORKDIR /app

# Copy Maven config and source code
COPY pom.xml .
# Download dependencies only (cache this layer)
RUN mvn dependency:go-offline -B

COPY src ./src

# Build the project
RUN mvn clean package -DskipTests

# Stage 2: Final runtime image
FROM openjdk:21-jdk-slim

WORKDIR /app

# Copy the jar from the builder stage
COPY --from=builder /app/target/sear-xng-mcp-server-1.0.0.jar app.jar

EXPOSE 9101

ENTRYPOINT ["java", "-jar", "app.jar"]