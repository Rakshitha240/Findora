# Build stage
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace

COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -q -DskipTests package

# Runtime stage
FROM eclipse-temurin:21-jre
WORKDIR /app

RUN useradd --system --create-home findora \
    && mkdir -p /home/findora/uploads \
    && chown -R findora:findora /home/findora
COPY --from=build /workspace/target/findora.jar app.jar
USER findora
ENV FINDORA_STORAGE_LOCATION=/home/findora/uploads

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar", "--spring.profiles.active=postgres"]
