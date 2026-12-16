FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY . .
RUN mvn -pl diary-xxljob-admin -am -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/diary-xxljob-admin/target/xxl-job-admin-*.jar /app/app.jar
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
