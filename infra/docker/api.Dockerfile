FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /workspace/api
COPY apps/api/.mvn .mvn
COPY apps/api/mvnw apps/api/pom.xml ./
RUN chmod +x mvnw && ./mvnw -B dependency:go-offline
COPY apps/api/src src
RUN ./mvnw -B package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S tejas && adduser -S tejas -G tejas
COPY --from=build /workspace/api/target/*.jar app.jar
USER tejas
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
