FROM maven:3.9.11-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml ./
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 mvn -B -ntp package

FROM eclipse-temurin:21-jre-alpine
RUN addgroup -S flightline && adduser -S flightline -G flightline
WORKDIR /app
COPY --from=build /app/target/flightline-api-0.1.0.jar app.jar
USER flightline
EXPOSE 8080
HEALTHCHECK --interval=15s --timeout=4s --start-period=45s --retries=4 CMD wget -q -O /dev/null http://127.0.0.1:8080/actuator/health || exit 1
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
