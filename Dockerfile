# Сборка
FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace
COPY mvnw pom.xml ./
COPY .mvn .mvn
# Зависимости отдельным слоем: пока pom.xml не менялся, они берутся из кэша
RUN ./mvnw -B -q dependency:go-offline
COPY src src
RUN ./mvnw -B -q -DskipTests package

# Запуск
FROM eclipse-temurin:21-jre
RUN useradd --system --create-home app
USER app
WORKDIR /home/app
COPY --from=build /workspace/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
