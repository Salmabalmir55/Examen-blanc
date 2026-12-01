FROM eclipse-temurin:17-jre
WORKDIR /app
COPY target/customer-query-service-1.0.0.jar app.jar
EXPOSE 8091
ENTRYPOINT ["java", "-jar", "app.jar"]
