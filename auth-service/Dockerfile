FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY target/*.jar app.jar
ENV JAVA_TOOL_OPTIONS="-Xmx256m -Xms64m"
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
