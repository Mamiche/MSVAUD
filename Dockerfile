FROM eclipse-temurin:24-jdk-alpine
ARG PROJECT_NAME
ARG VERSION
ENV TZ=Europe/Paris

LABEL ${PROJECT_NAME}.version=${VERSION}

ADD target/*.jar /app/app.jar

EXPOSE 8080

ENTRYPOINT java -Djavax.net.ssl.trustStore=$TRUSTSTORE_PATH -Djavax.net.ssl.trustStorePassword=$TRUSTSTORE_PASSWORD -jar /app/app.jar