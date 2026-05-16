FROM eclipse-temurin:25-jdk AS build
WORKDIR /app
COPY ../pom.xml ./pom.xml
COPY ../payment-commons ./payment-commons
COPY ../payment-service ./payment-service
COPY ../payment-executor-service/pom.xml ./payment-executor-service/pom.xml
RUN --mount=type=cache,target=/root/.m2 \
    apt-get update && apt-get install -y maven && \
    mvn -pl payment-commons,payment-service -am package -DskipTests -q

FROM eclipse-temurin:25-jre
RUN apt-get update && apt-get install -y curl && rm -rf /var/lib/apt/lists/*
WORKDIR /app
COPY --from=build /app/payment-service/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
