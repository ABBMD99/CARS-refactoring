# syntax=docker/dockerfile:1

FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build

COPY pom.xml .
COPY cars-common/pom.xml cars-common/
COPY cars-server/pom.xml cars-server/
COPY cars-client/pom.xml cars-client/
COPY cars-hospital/pom.xml cars-hospital/
COPY cars-api/pom.xml cars-api/
RUN mvn -B -q -pl cars-api -am dependency:go-offline

COPY cars-common/src cars-common/src
COPY cars-api/src cars-api/src
RUN mvn -B -q -pl cars-api -am package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
RUN useradd --system --no-create-home cars
COPY --from=build /build/cars-api/target/cars-api.jar /app/cars-api.jar
USER cars

ENV CARS_MONGODB_URI=mongodb://mongo:27017/?replicaSet=rs0
ENV CARS_API_PORT=8080
EXPOSE 8080

HEALTHCHECK --interval=5s --timeout=3s --retries=10 CMD curl -fsS http://localhost:8080/health || exit 1

ENTRYPOINT ["java", "-jar", "/app/cars-api.jar"]
