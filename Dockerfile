# Build the application
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src

RUN mvn -B clean package -DskipTests

# Run the application
FROM eclipse-temurin:21-jre

WORKDIR /app

RUN groupadd --system tracker \
    && useradd --system --gid tracker --create-home tracker \
    && mkdir -p /app/config \
    && chown -R tracker:tracker /app

COPY --from=build /app/target/job-tracker-1.0.0.jar /app/app.jar

RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*
    
USER tracker

EXPOSE 8080

ENTRYPOINT ["java", "-Dtracker.config.file=/app/config/database.properties", "-jar", "/app/app.jar"]