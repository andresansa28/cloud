FROM eclipse-temurin:17-jdk-alpine

WORKDIR /app

# Installa bash e curl necessari per il corretto funzionamento di mvnw su Alpine
RUN apk add --no-cache bash curl

# Copia i file di configurazione Maven e il wrapper per la cache dei layer
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./

# Assicura i permessi di esecuzione e pre-scarica le dipendenze
RUN chmod +x ./mvnw && ./mvnw dependency:go-offline -B

# Copia i sorgenti Java
COPY src/ src/

# Esponi la porta predefinita di Spring Boot
EXPOSE 8080

# Avvia Spring Boot con il wrapper Maven
CMD ["./mvnw", "spring-boot:run"]