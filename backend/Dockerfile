# Stage 1: Build executable JAR with Maven & Java 21
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
ENV MAVEN_OPTS="-Xmx512m"
RUN mvn clean package -DskipTests -B

# Stage 2: Run JAR on lightweight Java 21 JRE
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-Xmx384m", "-Duser.timezone=Asia/Jakarta", "-jar", "app.jar"]
