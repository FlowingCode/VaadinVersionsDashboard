# Multi-stage build, so the image builds on any Docker host (the donner demos
# runner is arm64) without a JDK or Maven on the runner itself.
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /src
COPY pom.xml .
RUN mvn -B -ntp -q dependency:go-offline
COPY src ./src
RUN mvn -B -ntp -q -DskipTests package && cp target/vaadin-versions-*.jar /app.jar

FROM eclipse-temurin:17-jre
EXPOSE 8080
# The app reads and writes its cache, supportedTools.json, in the working
# directory; mount a volume on /data to keep it across restarts.
WORKDIR /data
COPY --from=build /app.jar /app.jar
ENTRYPOINT ["java", "-Xmx384m", "-jar", "/app.jar"]
