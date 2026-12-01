FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
ENV RABBITMQ_HOST=rabbitmq
ENV NOTIFICATION_HTTP_URL=http://notification-service:8082
ENV NOTIFICATION_GRPC_HOST=notification-service
COPY target/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
