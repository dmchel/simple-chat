FROM maven:3.9-eclipse-temurin-25-alpine AS build
WORKDIR /app

COPY . .
RUN mvn clean package

FROM eclipse-temurin:25-jre-alpine
WORKDIR /app

COPY --from=build /app/client/target/client-*.jar app.jar
COPY client/start-chat.sh .

CMD echo "Run start-chat.sh to start chatting"