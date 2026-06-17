FROM eclipse-temurin:17-jre-alpine

# WHY WORKDIR?
# Set working directory inside container!
# All commands run from here!
WORKDIR /app

# Copy the built JAR
COPY target/eureka-server-1.0.0.jar app.jar

# WHY EXPOSE?
# Documents which port the app uses!
# Doesn't actually publish — docker-compose does that!
EXPOSE 8761

# Run the app
ENTRYPOINT ["java", "-jar", "app.jar"]