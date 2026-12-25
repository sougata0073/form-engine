FROM eclipse-temurin:21

WORKDIR /app

ARG SERVER_PORT
ARG DEBUG_PORT

COPY ./target/form-response-service-0.0.1-SNAPSHOT.jar app.jar

EXPOSE "${SERVER_PORT}"
EXPOSE "${DEBUG_PORT}"

CMD ["sh", "-c", "exec java -agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:${DEBUG_PORT} -jar app.jar"]