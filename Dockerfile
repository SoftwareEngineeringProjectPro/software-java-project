# Build: repository has mvnw.cmd and .mvn/wrapper properties but no Unix "mvnw" script
# and no committed maven-wrapper.jar (see .gitignore *.jar). The image's Maven runs the build.
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests clean package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/lumiere-restaurant-1.0.0-SNAPSHOT.jar /app/app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
