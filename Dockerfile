FROM openjdk:17-jdk-slim

RUN apt-get update && apt-get install -y \
    iputils-ping \
    curl \
    wget \
    && rm -rf /var/lib/apt/lists/*


WORKDIR /app

COPY build/libs/ktor-app-0.0.1-SNAPSHOT.jar app.jar

COPY src/main/resources/application.conf /app/resources/application.conf

EXPOSE 8080

CMD ["java", "-jar", "app.jar"]
