FROM eclipse-temurin:25
COPY . .
ARG JAR_FILE=build/libs/studyhub-backend-0.0.1-SNAPSHOT.jar
RUN ["./gradlew", "bootJar"]
ENTRYPOINT ["java", "-jar", "build/libs/studyhub-backend-0.0.1-SNAPSHOT.jar"]
EXPOSE 8080
