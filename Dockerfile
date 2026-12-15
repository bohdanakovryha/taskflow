FROM maven:3.9-eclipse-temurin-21
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B -q clean package -DskipTests
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "target/taskflow-app-0.1.0-SNAPSHOT.jar"]
