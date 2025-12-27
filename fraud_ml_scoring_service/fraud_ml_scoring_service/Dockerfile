# Multi-stage Dockerfile for fraud-ml-scoring-service (includes model file)
FROM maven:3.9.0-eclipse-temurin-17 AS build
WORKDIR /workspace/app
COPY pom.xml .
COPY model ./model
COPY src ./src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY --from=build /workspace/app/target/*-SNAPSHOT.jar app.jar
# Copy model from build context into runtime image (if built into jar, redundant but safe)
COPY --from=build /workspace/app/model /app/model
ENV SPRING_PROFILES_ACTIVE=default
EXPOSE 8084
ENTRYPOINT ["java","-jar","/app.jar"]