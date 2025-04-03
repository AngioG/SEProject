FROM maven:3.9.9-eclipse-temurin-11 as build-stage

COPY . .

RUN mvn clean install -P PROD -DskipTests

FROM openjdk:23-jdk as production-stage

COPY --from=build-stage /target/ImagineframeBackend.jar ImaginefameBackend.jar

ENTRYPOINT ["java", "-jar", "ImaginefameBackend.jar"]