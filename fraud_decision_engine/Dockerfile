# Multi-stage Dockerfile for fraud-decision-engine (Kafka + RabbitMQ client)
FROM maven:3.9.0-eclipse-temurin-17 AS build
WORKDIR /workspace/app
COPY fraud_decision_engine/pom.xml .
COPY fraud_decision_engine/src ./src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY --from=build /workspace/app/target/*-SNAPSHOT.jar app.jar
ENV SPRING_PROFILES_ACTIVE=default
EXPOSE 8085
ENTRYPOINT ["java","-jar","/app.jar"]