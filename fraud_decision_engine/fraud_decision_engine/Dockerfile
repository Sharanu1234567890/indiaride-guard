# Multi-stage Dockerfile for fraud-ml-scoring-service (model embedded in jar)
FROM maven:3.9.0-eclipse-temurin-17 AS build
WORKDIR /workspace/app
COPY pom.xml .
COPY src ./src
# package the app (includes resources/model/* if present)
RUN mvn -B -DskipTests package

FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
# copy built jar
COPY --from=build /workspace/app/target/*-SNAPSHOT.jar app.jar
ENV SPRING_PROFILES_ACTIVE=default
EXPOSE 8084
ENTRYPOINT ["java","-jar","/app.jar"]