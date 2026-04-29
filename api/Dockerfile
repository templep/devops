FROM maven:3.9.11-eclipse-temurin-17 AS build
WORKDIR /build

COPY . .
RUN mvn -B -DskipTests package

FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

RUN useradd --system --uid 1001 --create-home appuser

COPY --from=build /build/target/quarkus-app/lib ./lib
COPY --from=build /build/target/quarkus-app/*.jar ./
COPY --from=build /build/target/quarkus-app/app ./app
COPY --from=build /build/target/quarkus-app/quarkus ./quarkus

RUN chown -R appuser:appuser /app
USER appuser

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "quarkus-run.jar"]