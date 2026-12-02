FROM maven:3.9.11-eclipse-temurin-17 AS build
WORKDIR /build
COPY profissionais-service/pom.xml .
COPY profissionais-service/src ./src
RUN mvn --batch-mode --no-transfer-progress -DskipTests package

FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY --from=build /build/target/profissionais-service-*.jar app.jar
COPY --chmod=755 docker/start.sh /app/start.sh
ENV SPRING_PROFILES_ACTIVE=prod PORT=8080
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["/bin/sh", "/app/start.sh"]
