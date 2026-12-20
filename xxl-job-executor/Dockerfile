FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY . .
RUN mvn -pl diary-xxljob-executor -am -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/diary-xxljob-executor/target/diary-xxljob-executor-*.jar /app/app.jar
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
