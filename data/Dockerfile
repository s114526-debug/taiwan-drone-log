# 第一階段：使用 Maven 與 JDK 21 編譯打包專案
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# 第二階段：使用輕量級 JRE 21 執行網站
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar

# 若你想把本機現有的資料庫與上傳照片一起帶上雲端，保留下面兩行
COPY data ./data
COPY uploads ./uploads

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]