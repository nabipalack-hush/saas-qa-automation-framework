FROM maven:3.9-eclipse-temurin-11

WORKDIR /app

# Cache dependencies first (layer caching — only re-downloads if pom.xml changes)
COPY pom.xml .
RUN mvn dependency:go-offline -q

# Copy source
COPY src ./src

CMD ["mvn", "clean", "test", "-Dsuite=testng-api.xml"]
