# Multi-stage Dockerfile for driver-behavior-service
FROM maven:3.9.0-eclipse-temurin-17 AS build
WORKDIR /workspace/app
COPY driver-behavior-service/pom.xml .
COPY driver-behavior-service/src ./src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY --from=build /workspace/app/target/*-SNAPSHOT.jar app.jar
ENV SPRING_PROFILES_ACTIVE=default
EXPOSE 8082
ENTRYPOINT ["java","-jar","/app.jar"]