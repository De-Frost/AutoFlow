#Etapa 1: Compilacion
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY . .
RUN mvn -f pom.xml clean package -DskipTests

#Etapa 2: Creacion de la Imagen Final
FROM eclipse-temurin:21-jre
WORKDIR /app
#Las fechas de la app usan la hora de Costa Rica
ENV TZ=America/Costa_Rica
COPY --from=build /app/target/*.jar ./app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]
