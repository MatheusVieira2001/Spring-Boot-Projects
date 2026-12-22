FROM node:24-alpine AS frontend
WORKDIR /app/frontend
ARG VITE_STOREFRONT_URL=http://localhost:8081/
ARG VITE_ADMIN_URL=http://localhost:8082/
ARG VITE_INTERNAL_URL=http://localhost:8083/
ENV VITE_STOREFRONT_URL=$VITE_STOREFRONT_URL
ENV VITE_ADMIN_URL=$VITE_ADMIN_URL
ENV VITE_INTERNAL_URL=$VITE_INTERNAL_URL
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci
COPY frontend/ ./
COPY src/main/resources/static/styles.css /app/src/main/resources/static/styles.css
RUN npm run build

FROM maven:3.9-eclipse-temurin-25-alpine AS backend-build
WORKDIR /app
COPY pom.xml ./
RUN mvn -B -q dependency:go-offline
COPY src/ ./src/
COPY --from=frontend /app/src/main/resources/static/ ./src/main/resources/static/
RUN mvn -B -q -DskipTests package

FROM eclipse-temurin:25-jre-alpine
WORKDIR /app
COPY --from=backend-build /app/target/matheus-0.0.1-SNAPSHOT.war app.war
EXPOSE 8080
ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-jar", "/app/app.war"]
