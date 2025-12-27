# Multi-stage Dockerfile for notification-service (RabbitMQ consumer)
FROM maven:3.9.0-eclipse-temurin-17 AS build
WORKDIR /workspace/app
COPY notification_service/pom.xml .
COPY notification_service/src ./src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY --from=build /workspace/app/target/*-SNAPSHOT.jar app.jar
ENV SPRING_PROFILES_ACTIVE=default
EXPOSE 8086
ENTRYPOINT ["java","-jar","/app.jar"]