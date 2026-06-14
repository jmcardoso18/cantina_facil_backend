# Estágio 1: Build da aplicação com Maven
FROM maven:3.8.5-openjdk-17-slim AS build
WORKDIR /app

# Copia os arquivos do contexto
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .
COPY src src

# Dá permissão, limpa e empacota o projeto em um único arquivo JAR
RUN chmod +x ./mvnw
RUN ./mvnw clean package -DskipTests

# Estágio 2: Imagem leve de execução
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Copia o arquivo .jar gerado no estágio anterior
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

# Executa o JAR diretamente de forma segura
ENTRYPOINT ["java", "-jar", "app.jar"]