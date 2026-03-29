FROM openjdk:21-jdk-slim

WORKDIR /app

COPY gradlew .
COPY gradle gradle
COPY build.gradle .
COPY settings.gradle .
COPY src src

RUN ./gradlew build -x test

EXPOSE 3002

CMD ["java", "-jar", "build/libs/user-service-0.0.1-SNAPSHOT.jar"]
