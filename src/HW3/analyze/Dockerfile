FROM gradle:9.2.0-jdk21 AS build
USER root
WORKDIR /workspace
COPY . .
RUN gradle :src:HW3:analyze:bootJar --no-daemon

FROM eclipse-temurin:21-jre-alpine
RUN apk add --no-cache gcc musl-dev
WORKDIR /app
COPY --from=build /workspace/src/HW3/analyze/build/libs/analyze.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]
