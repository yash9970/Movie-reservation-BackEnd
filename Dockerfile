# Stage 1: Build all services
FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app

# Copy all source code
COPY . .

# Build all modules
RUN mvn clean package -DskipTests

# Stage 2: Runtime
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

# Install supervisor and nginx
RUN apt-get update && apt-get install -y supervisor nginx && rm -rf /var/lib/apt/lists/*

# Copy JARs from build stage
# We assume the JAR names follow a pattern or we rename them for consistency
COPY --from=build /app/eureka-server/target/*.jar /app/eureka-server.jar
COPY --from=build /app/api-gateway/target/*.jar /app/api-gateway.jar
COPY --from=build /app/auth-service/target/*.jar /app/auth-service.jar
COPY --from=build /app/user_service/target/*.jar /app/user-service.jar
COPY --from=build /app/movie-service/target/*.jar /app/movie-service.jar
COPY --from=build /app/theater-service/target/*.jar /app/theater-service.jar
COPY --from=build /app/booking-service/target/*.jar /app/booking-service.jar

# Copy configurations
COPY deployment/supervisord.conf /etc/supervisor/conf.d/supervisord.conf
COPY deployment/nginx.conf /etc/nginx/sites-available/default
RUN ln -sf /etc/nginx/sites-available/default /etc/nginx/sites-enabled/default

# Create log directory
RUN mkdir -p /var/log/supervisor /var/run/nginx && chmod -R 777 /var/log /var/run/nginx

# Expose the magic port for Hugging Face
EXPOSE 7860

# Start Supervisor (which starts everything else)
CMD ["/usr/bin/supervisord", "-c", "/etc/supervisor/conf.d/supervisord.conf"]
