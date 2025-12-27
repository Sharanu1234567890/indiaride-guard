# Multi-stage Dockerfile for ride-service
FROM maven:3.9.0-eclipse-temurin-17 AS build
WORKDIR /workspace/app
COPY ride_service/pom.xml .
COPY ride_service/src ./src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY --from=build /workspace/app/target/*-SNAPSHOT.jar app.jar
ENV SPRING_PROFILES_ACTIVE=default
EXPOSE 8081
ENTRYPOINT ["java","-jar","/app.jar"]