# Etapa de construção (build)
FROM openjdk:21-jdk-slim AS build

# Instalar ferramentas necessárias
RUN apt-get update && apt-get install -y bash dos2unix

# Configurar o diretório de trabalho
WORKDIR /app

# Copiar os arquivos do projeto para o container
COPY . .

# Corrigir terminações de linha do arquivo gradlew
RUN dos2unix gradlew

# Garantir permissões para o Gradle Wrapper
RUN chmod +x gradlew

# Realizar o build do projeto usando o Gradle Wrapper
RUN bash ./gradlew clean build --no-daemon

# Etapa de execução (runtime)
FROM openjdk:21-jdk-slim

# Configurar o diretório de trabalho
WORKDIR /app

# Copiar o JAR gerado da etapa de build
COPY --from=build /app/build/libs/filoo-0.0.1-SNAPSHOT.jar app.jar

# Expor a porta que a aplicação usa
EXPOSE 8080

# Comando para executar a aplicação
ENTRYPOINT ["java", "-jar", "app.jar"]
