FROM eclipse-temurin:25-jdk AS build
WORKDIR /app
COPY ../pom.xml ./pom.xml
COPY ../payment-commons ./payment-commons
COPY ../payment-executor-service ./payment-executor-service
COPY ../payment-service/pom.xml ./payment-service/pom.xml
RUN --mount=type=cache,target=/root/.m2 \
    apt-get update && apt-get install -y maven && \
    mvn -pl payment-commons,payment-executor-service -am package -DskipTests -q

FROM eclipse-temurin:25-jre
RUN apt-get update && apt-get install -y curl && rm -rf /var/lib/apt/lists/*
WORKDIR /app
COPY --from=build /app/payment-executor-service/target/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
