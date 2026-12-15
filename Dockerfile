# One Dockerfile for every service: docker build --build-arg MODULE=user-service .
# ---- Build stage ----
FROM maven:3.9-eclipse-temurin-17 AS build
ARG MODULE
WORKDIR /app
COPY pom.xml .
COPY service-registry/pom.xml service-registry/
COPY config-server/pom.xml config-server/
COPY api-gateway/pom.xml api-gateway/
COPY hotel-service/pom.xml hotel-service/
COPY user-service/pom.xml user-service/
COPY rating-service/pom.xml rating-service/
COPY ${MODULE}/src ${MODULE}/src
RUN mvn -B -q -pl ${MODULE} -am package -DskipTests

# ---- Run stage ----
FROM eclipse-temurin:17-jre
ARG MODULE
WORKDIR /app
RUN useradd --system --uid 1001 spring
USER spring
COPY --from=build /app/${MODULE}/target/app.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
