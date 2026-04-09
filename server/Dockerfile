FROM maven:3.9.14-azulzulu-25 AS build
WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline

COPY src ./src
RUN mvn clean package

FROM azul/zulu-openjdk-alpine:25-jre-latest
WORKDIR /app

COPY --from=build /app/target/*.jar app.jar
COPY src/main/resources/bad_words.txt bad_words.txt
COPY src/main/resources/log4j2.xml log4j2.xml

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "app.jar"]