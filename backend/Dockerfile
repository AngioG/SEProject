FROM maven@sha256:f1e4a85afafe57aef902d6c0557ecefa06c3c84100d1ca2a17944d3d39252751 as build-stage

COPY . .

RUN mvn clean install -P PROD -DskipTests

FROM openjdk:23-jdk as production-stage

COPY --from=build-stage /target/ImagineframeBackend.jar ImaginefameBackend.jar

ENTRYPOINT ["java", "-jar", "ImaginefameBackend.jar"]