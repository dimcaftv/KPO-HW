FROM gradle:9.2.0-jdk21 AS build
USER root
WORKDIR /workspace
COPY . .
RUN gradle :src:HW4:payments:bootJar --no-daemon

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /workspace/src/HW4/payments/build/libs/payments.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]
