FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -q clean package -DskipTests

FROM eclipse-temurin:21-jre
COPY --from=build /app/target/queueless-1.0.0.jar app.jar
EXPOSE 8008
ENTRYPOINT ["java","-jar","/app.jar"]
