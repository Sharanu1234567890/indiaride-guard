# Multi-stage Dockerfile for route-intelligence-service
FROM maven:3.9.0-eclipse-temurin-17 AS build
WORKDIR /workspace/app
COPY route_intelligence_service/pom.xml .
COPY route_intelligence_service/src ./src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY --from=build /workspace/app/target/*-SNAPSHOT.jar app.jar
ENV SPRING_PROFILES_ACTIVE=default
EXPOSE 8083
ENTRYPOINT ["java","-jar","/app.jar"]