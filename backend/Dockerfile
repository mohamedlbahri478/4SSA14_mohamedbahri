# ===== Image de l'API Spring Boot =====
# Le JAR est produit par Maven (mvn clean package) avant le docker build (etape Jenkins).
FROM eclipse-temurin:17-jre-alpine
LABEL maintainer="Bahri Mohamed"
WORKDIR /app
COPY target/gestion-produits.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
