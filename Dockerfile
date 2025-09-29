FROM openjdk:21-jdk-slim

WORKDIR /app

COPY target/sear-xng-mcp-server-1.0.0.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]