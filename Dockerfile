FROM eclipse-temurin:25-jdk-noble AS build
WORKDIR /src
COPY . .
RUN sh gradlew :api:bootJar --no-daemon && cp api/build/libs/*.jar /metamon.jar

FROM eclipse-temurin:25-jre-noble
WORKDIR /app
RUN groupadd --system metamon && useradd --system --gid metamon metamon
COPY --from=build /metamon.jar /app/metamon.jar
USER metamon
EXPOSE 8780
ENTRYPOINT ["java", "-jar", "/app/metamon.jar"]
