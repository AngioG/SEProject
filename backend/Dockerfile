FROM maven as build-stage

RUN mvn clean install -P PROD -DskipTests

FROM openjdk:23-jdk as production-stage

#COPY ./target/ImagineframeBackend.jar ImaginefameBackend.jar

#ENTRYPOINT ["java", "-jar", "ImaginefameBackend.jar"]