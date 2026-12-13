FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY . .
RUN ./mvnw -q clean package -DskipTests
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/booking-backend-*.jar app.jar
ENTRYPOINT ["java","-jar","/app/app.jar"]
