# 스마트폰 스펙 비교 웹사이트 - Render 배포용
# 1단계(build): JDK로 src 폴더의 .java 파일을 컴파일한다
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY src ./src
COPY lib ./lib
RUN mkdir out && javac -encoding UTF-8 -cp "lib/*" -d out $(find src -name "*.java")

# 2단계(run): 실행에 필요한 것만 담아 가볍게 만든다
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/out ./out
COPY lib ./lib
COPY data ./data
COPY web ./web
# Render가 PORT 환경 변수(기본 10000)를 주면 Main이 그 값을 읽는다
EXPOSE 10000
CMD ["java", "-cp", "out:lib/*", "app.Main"]
