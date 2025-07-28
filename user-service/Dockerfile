FROM openjdk:24-jdk-slim

WORKDIR /app

COPY build/libs/*.jar app.jar

RUN mkdir -p logs

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "app.jar"] 