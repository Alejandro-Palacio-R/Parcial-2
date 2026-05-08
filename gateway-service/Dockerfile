FROM node:22-alpine AS frontend-build
WORKDIR /frontend
COPY gateway-service/frontend/package*.json ./
RUN npm install
COPY gateway-service/frontend .
RUN npm run build

FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY . .
RUN rm -rf gateway-service/src/main/resources/static/*
COPY --from=frontend-build /frontend/dist gateway-service/src/main/resources/static
RUN mvn -pl gateway-service -am package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/gateway-service/target/gateway-service-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
