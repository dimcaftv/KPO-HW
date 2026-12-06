FROM gradle:9.2.0-jdk21 AS build
USER root
WORKDIR /workspace
COPY . .
RUN gradle :src:HW3:gateway:bootJar --no-daemon

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /workspace/src/HW3/gateway/build/libs/gateway.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
