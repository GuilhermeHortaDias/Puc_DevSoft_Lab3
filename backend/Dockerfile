FROM eclipse-temurin:21-jdk-jammy AS build
WORKDIR /build
COPY .mvn .mvn
COPY mvnw pom.xml ./
COPY src src
RUN sh mvnw -B -ntp -DskipTests package

FROM eclipse-temurin:21-jre-jammy
RUN groupadd --gid 10001 moeda \
    && useradd --uid 10001 --gid moeda --no-create-home moeda
WORKDIR /app
COPY --from=build --chown=moeda:moeda /build/target/moeda-estudantil-0.0.1-SNAPSHOT.jar app.jar
USER moeda
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=65.0 -XX:+ExitOnOutOfMemoryError"
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
