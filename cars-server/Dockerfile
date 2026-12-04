# syntax=docker/dockerfile:1

FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build

COPY pom.xml .
COPY cars-common/pom.xml cars-common/
COPY cars-server/pom.xml cars-server/
COPY cars-client/pom.xml cars-client/
COPY cars-hospital/pom.xml cars-hospital/
COPY cars-api/pom.xml cars-api/
RUN mvn -B -q -pl cars-server -am dependency:go-offline

COPY cars-common/src cars-common/src
COPY cars-server/src cars-server/src
RUN mvn -B -q -pl cars-server -am package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
RUN useradd --system --no-create-home cars
COPY --from=build /build/cars-server/target/cars-server.jar /app/cars-server.jar
USER cars

ENV CARS_MONGODB_URI=mongodb://mongo:27017/?replicaSet=rs0
ENV CARS_POLL_INTERVAL_MS=3000

ENTRYPOINT ["java", "-jar", "/app/cars-server.jar"]
