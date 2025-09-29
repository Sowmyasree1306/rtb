# Use a multi-stage build
FROM openjdk:17-jdk-slim as builder

# Set working directory
WORKDIR /app

# Copy the Maven wrapper and pom.xml
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .

# Cache Maven dependencies
RUN ./mvnw dependency:go-offline

# Copy the rest of the application code
COPY src src

# Build the application
RUN ./mvnw package -DskipTests

# Second stage: Runtime image
FROM openjdk:17-jre-slim

# Set working directory
WORKDIR /app

# Copy the built JAR from the builder stage
COPY --from=builder /app/target/*.jar app.jar

# Expose the port if your Spring Boot app has a web server (though this one might not)
# EXPOSE 8080

# Define entrypoint
ENTRYPOINT ["java", "-jar", "app.jar"]

# Example of how to pass environment variables (similar to Go's getEnvValue)
# ENV RTBAGG_BROKERLIST=kafka:9092
# ENV RTBAGG_MYSQLHOST=web_db
# ENV RTBAGG_ESAGGURL=http://192.168.2.102:9200