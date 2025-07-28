FROM openjdk:24-jdk-slim

WORKDIR /app

COPY build/libs/*.jar app.jar

RUN mkdir -p logs

EXPOSE 8000

ENTRYPOINT ["java", "-jar", "app.jar"] 