# 1단계: JAR 빌드
# JAR은 CPU 종류와 무관하므로 항상 빌드하는 컴퓨터의 CPU로 실행한다 (ARM 이미지도 빠르게 빌드)
FROM --platform=$BUILDPLATFORM eclipse-temurin:21-jdk AS builder
WORKDIR /app

# 의존성을 먼저 받아 두면 소스만 바뀌었을 때 다시 받지 않는다
COPY gradlew settings.gradle.kts build.gradle.kts ./
COPY gradle gradle
RUN ./gradlew dependencies --no-daemon

# 테스트는 CI에서 실행하므로 JAR만 만든다
COPY src src
RUN ./gradlew bootJar --no-daemon

# 2단계: 실행
FROM eclipse-temurin:21-jre
WORKDIR /app

ENV TZ=Asia/Seoul

COPY --from=builder /app/build/libs/*.jar app.jar

# root가 아닌 일반 사용자로 실행
USER 1000:1000

EXPOSE 8080

# 배열 형식으로 써야 종료 신호가 앱에 바로 전달된다
ENTRYPOINT ["java", "-jar", "app.jar"]
