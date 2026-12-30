FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /backend
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
RUN mvn -B clean package -DskipTests

FROM amazoncorretto:21-alpine
WORKDIR /backend
COPY --from=build /backend/target/journal-service-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java","-jar","/backend/app.jar"]