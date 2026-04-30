# Build stage
FROM maven:3.8.1-openjdk-11 AS builder

WORKDIR /app

# Copy source files
COPY . .

# Build the application
RUN mvn clean package -DskipTests

# Runtime stage
FROM azul/zulu-openjdk:11

WORKDIR /app

# Copy the built runner jar and lib dependencies (Quarkus thin jar requires lib folder)
COPY --from=builder /app/target/tlcdemoApp-1.0.0-SNAPSHOT-runner.jar /app/application.jar
COPY --from=builder /app/target/lib /app/lib

EXPOSE 8080

# Run the application
CMD ["java", "-jar", "/app/application.jar"]
