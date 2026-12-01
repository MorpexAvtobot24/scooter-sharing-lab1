FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
ENV RABBITMQ_HOST=rabbitmq
COPY target/*.jar app.jar
EXPOSE 8082 9090
ENTRYPOINT ["java", "-jar", "app.jar"]
