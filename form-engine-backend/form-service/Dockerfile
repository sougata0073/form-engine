FROM eclipse-temurin:21

WORKDIR /app

ARG SERVER_PORT

COPY ./target/form-service-0.0.1-SNAPSHOT.jar app.jar

EXPOSE "${SERVER_PORT}"

CMD [ "java", "-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005", "-jar", "app.jar" ]
