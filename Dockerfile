FROM amazoncorretto:17.0.4-alpine3.15
EXPOSE 8080
ARG JAR_FILE
COPY target/${JAR_FILE}.jar app.jar
ENTRYPOINT ["java","-Xmx512m","-jar","/app.jar"]
