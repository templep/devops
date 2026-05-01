FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app

COPY . .


RUN mvn package -DskipTests -Dquarkus.package.type=fast-jar

FROM eclipse-temurin:17-jre
WORKDIR /app

COPY --from=build /app/target/quarkus-app/ .

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "quarkus-run.jar"]