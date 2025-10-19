FROM openjdk:17

WORKDIR /app

COPY target/air-up-down-bot*.jar app.jar

CMD ["java", "-jar", "app.jar"]