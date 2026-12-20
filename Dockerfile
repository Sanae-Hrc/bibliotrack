
# ==========================================
# ETAPE 1 : BUILD AVEC MAVEN
# ==========================================
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /src

COPY pom.xml mvnw ./
COPY .mvn .mvn

RUN chmod +x mvnw && ./mvnw -B -ntp dependency:go-offline

COPY src ./src

RUN ./mvnw -B -ntp package -DskipTests

# ==========================================
# ETAPE 2 : IMAGE D'EXECUTION
# ==========================================
FROM eclipse-temurin:17-jre

LABEL org.opencontainers.image.authors="sanaehorchi2002@gmail.com"
LABEL org.opencontainers.image.version="1.0"

WORKDIR /app

COPY --from=build /src/target/bibliotrack-1.0.0-SNAPSHOT.jar app.jar

RUN useradd --create-home --uid 10001 appuser

USER 10001

EXPOSE 5000

ENTRYPOINT ["java", "-jar", "app.jar"]
