# IndiaRide Guard

Overview
- Microservices backend to detect unsafe driving and fraud using hybrid messaging.
- Java 17 + Spring Boot 3.x, clean architecture, one responsibility per service.
- Kafka for high-throughput streaming (ride lifecycle, telemetry, ML score).
- RabbitMQ for reliable command/delivery style messaging (decision -> notification).
- MySQL per stateful service (no shared DB).

Services
- api-gateway (8080) - skeleton
- ride-service (8081) - create ride, update status, publishes Kafka events
- driver-behavior-service (8082) - consumes ride events, records behavior, publishes snapshot
- route-intelligence-service (8083) - consumes location & ride.started, publishes route deviation
- fraud-ml-scoring-service (8084) - POST /ml/score returns risk score (model loaded at startup)
- fraud-decision-engine (8085) - consumes behavior/route/ml events, applies rules, publishes decision to Kafka + RabbitMQ
- notification-service (8086) - consumes RabbitMQ decision queues and "sends" notifications (mocked)
- audit-service (8088) - consumes important Kafka topics and persists immutable audit logs

Event Topics (Kafka)
- indiaride.ride.requested, indiaride.ride.accepted, indiaride.ride.started, indiaride.ride.cancelled, indiaride.ride.completed
- indiaride.behavior.snapshot
- indiaride.route.deviation
- indiaride.ml.score
- indiaride.decision

RabbitMQ
- Exchange: indiaride.decisions.exchange (topic)
- Routing keys: decision.{action} (e.g., decision.BLOCK)
- Queues: indiaride.notify.warn.queue, indiaride.notify.block.queue, indiaride.notify.allow.queue

Run locally
1. Build each service JARs:
   mvn -T 1C -pl ride-service,driver-behavior-service,route-intelligence-service,fraud-ml-scoring-service,fraud-decision-engine,notification-service,audit-service,api-gateway clean package

2. Start:
   docker-compose up --build

3. Example flows:
    - Create ride:
      POST http://localhost:8081/api/v1/rides
      Body: {"passengerId":"p1","driverId":"d1","pickup":"A","destination":"B"}
    - Update status:
      POST http://localhost:8081/api/v1/rides/status
      Body: {"rideId":"<id>","status":"ACCEPTED"}
    - ML score:
      POST http://localhost:8084/ml/score
      Body: {"driverId":"d1","features":[0.1,0.2,0.3,0.4]}

Notes & next steps
- Replace heuristic detectors and simple ML loader with production-grade components.
- Add schema migrations (Flyway), metrics, security, and proper secrets management.
- Use transactional outbox pattern if you require atomic DB + Kafka writes.