FROM maven:3.9.14-azulzulu-25 AS build
WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline

COPY src ./src
RUN mvn clean package

FROM azul/zulu-openjdk-alpine:25-jre-latest
WORKDIR /app

COPY --from=build /app/target/*.jar app.jar
COPY start-chat.sh .

ENTRYPOINT []