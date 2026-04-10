FROM maven:3.9-eclipse-temurin-25-alpine AS build
WORKDIR /app

COPY . .
RUN mvn clean package

FROM eclipse-temurin:25-jre-alpine
WORKDIR /app

COPY --from=build /app/server/target/server-*.jar app.jar
COPY server/src/main/resources/bad_words.txt bad_words.txt
COPY server/src/main/resources/log4j2.xml log4j2.xml

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "app.jar"]