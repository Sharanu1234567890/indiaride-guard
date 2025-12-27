# Multi-stage Dockerfile for api-gateway
# Build stage
FROM maven:3.9.0-eclipse-temurin-17 AS build
WORKDIR /workspace/app
COPY api_gateway/pom.xml .
COPY api_gateway/src ./src
RUN mvn -B -DskipTests package

# Run stage
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
# copy built jar (assumes single jar in target/)
COPY --from=build /workspace/app/target/*-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app.jar"]