# Stage 1: Build the application
FROM maven:3.9.6-eclipse-temurin-17-alpine AS build
WORKDIR /app

# Copy pom.xml and download dependencies to optimize caching
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code and build the package
COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Create secure runtime image
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Create a non-root system user for safety
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

# Copy built jar from build stage
COPY --from=build /app/target/theater-service-0.0.1-SNAPSHOT.jar app.jar

# Expose server port
EXPOSE 8084

# Command execution entry point
ENTRYPOINT ["java", "-jar", "app.jar"]
