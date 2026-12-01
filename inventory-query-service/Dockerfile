FROM eclipse-temurin:17-jre
WORKDIR /app
COPY target/inventory-query-service-1.0.0.jar app.jar
EXPOSE 8092
ENTRYPOINT ["java", "-jar", "app.jar"]
