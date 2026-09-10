# ==========================================
# 1단계: Spring Boot JAR 빌드
# ==========================================
FROM eclipse-temurin:21-jdk AS build

WORKDIR /app

# Gradle Wrapper 및 빌드 설정 파일 복사
COPY gradlew .
COPY gradle ./gradle
COPY build.gradle .
COPY settings.gradle .

# 실행 권한 부여
RUN chmod +x gradlew

# 소스 코드 복사
COPY src ./src

# Spring Boot 실행 JAR 생성
RUN ./gradlew bootJar --no-daemon


# ==========================================
# 2단계: Spring Boot 실행
# ==========================================
FROM eclipse-temurin:21-jre

WORKDIR /app

# 1단계에서 생성된 실행 JAR만 복사
COPY --from=build /app/build/libs/jwt-auth-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]