# ====== build stage ======
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app

COPY pom.xml .
COPY core core
COPY persistence persistence
COPY web web

# тести виконує GitHub Actions перед оновленням гілки deploy
RUN mvn -B -ntp -pl web -am package -DskipTests

# ====== runtime stage ======
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

COPY --from=build /app/web/target/*.jar app.jar

EXPOSE 8080

# безкоштовний інстанс Render має 512 МБ RAM
ENV JAVA_OPTS="-XX:MaxRAMPercentage=60 -XX:+UseSerialGC"

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
