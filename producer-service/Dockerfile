FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY . .
RUN mvn clean package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /build/producer-service/target/producer-service-*.jar app.jar
COPY ../otel-agent.jar /app/otel-agent.jar
EXPOSE 8082
EXPOSE 5005
ENTRYPOINT ["sh", "-c", "java -agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=5005 -javaagent:/app/otel-agent.jar -Dotel.java.disabled-instrumentations=log4j-context-data,jboss-logmanager,log4j2,slf4j,logback -jar app.jar"]
