# ============================================================
# 게시판 이미지를 만들기 위한 빌드 환경 설정
# ============================================================

# Ex08에서 build.gradle과 같은 위치에 확장자 없이 Dockerfile이라는 이름으로 저장함
# 학생용 프로젝트는 아직 compose.yaml에 db만 있으므로 이 단계에서는 파일만 작성함
# Ex09_1의 app 설정을 compose.yaml 끝에 추가하고 저장한 뒤 이미지를 빌드함
#
# MySQL은 공식 이미지를 내려받아 사용하고 게시판 이미지는 이 파일의 명령에 따라 직접 만듦
# FROM을 두 번 사용해 자바 소스를 빌드할 환경과 게시판을 실행할 환경을 구분함
#
# ------------------------------------------------------------
# 단계         | 사용할 환경 | 수행할 작업
# ------------------------------------------------------------
# 첫 번째 FROM | JDK 17      | Java 소스 컴파일, 테스트, 실행용 JAR 생성
# 두 번째 FROM | JRE 17      | 완성된 JAR를 복사해 게시판 실행
#
# JDK에는 Java 소스를 컴파일하는 개발 도구가 들어 있고 JRE에는 실행에 필요한 도구가 들어 있음
#
# eclipse-temurin | 자바 실행 환경을 제공하는 이미지 이름
# 17-jdk-jammy    | Java 17 개발 도구와 Ubuntu 22.04 기반 환경을 지정하는 태그
# AS build        | 첫 번째 단계에 build라는 이름을 붙여 다음 단계에서 참조함
FROM eclipse-temurin:17-jdk-jammy AS build

# 빌드 단계에서 명령을 실행할 작업 폴더 설정
# /workspace는 이미지 안의 경로이며 내 PC의 프로젝트 폴더는 변경되지 않음
# 아래에서 상대 경로로 지정한 복사 목적지와 RUN 명령은 이 위치를 기준으로 처리함
WORKDIR /workspace


# ============================================================
# Gradle 실행에 필요한 파일과 게시판 소스 복사
# ============================================================

# COPY의 왼쪽에는 빌드 컨텍스트에서 가져올 경로를 적고 오른쪽에는 복사할 위치를 적음
# Ex07의 .dockerignore에서 허용한 gradle 폴더 안의 파일들을 이미지로 복사함
#
# 예를 들어 gradle/wrapper/gradle-wrapper.jar 파일의 복사 위치
# 내 PC     | 프로젝트 폴더 아래의 gradle/wrapper/gradle-wrapper.jar
# 빌드 환경 | /workspace/gradle/wrapper/gradle-wrapper.jar
COPY gradle/ gradle/

# 마지막 ./는 현재 작업 폴더인 /workspace를 의미함
# 앞에 나열한 세 파일을 모두 같은 위치로 복사함
#
# gradlew         | Linux에서 Gradle Wrapper를 실행하는 스크립트
# settings.gradle | 프로젝트 이름과 플러그인 저장소 설정
# build.gradle    | 의존성, 컴파일, 테스트, JAR 생성 방법 설정
COPY gradlew settings.gradle build.gradle ./

# Windows에서 준비한 gradlew를 Linux 환경에서 실행할 수 있도록 정리함
# sed -i           | 이미지에 복사된 파일을 직접 수정함
# s/\r$//          | Windows 줄바꿈인 CRLF에서 줄 끝의 CR을 제거해 LF만 남김
# &&               | 앞 명령이 성공했을 때만 뒤 명령을 실행함
# chmod +x gradlew | gradlew에 실행 권한을 추가함
#
# 이미지 안에서 처리하므로 PC에 있는 원본 gradlew의 내용과 권한은 유지됨
RUN sed -i 's/\r$//' gradlew && chmod +x gradlew

# 게시판 Java 소스, 설정 파일, 화면 파일, 테스트 코드를 /workspace/src로 복사함
# src를 마지막에 복사하면 소스만 수정했을 때 앞 단계의 파일 준비 결과를 재사용할 수 있음
# Docker가 이전 빌드 결과를 보관했다가 다시 사용하는 기능을 빌드 캐시라고 함
COPY src/ src/


# ============================================================
# 자동 테스트 실행 및 게시판 JAR 생성
# ============================================================

# RUN은 이미지를 만드는 동안 실행하는 명령
# ------------------------------------------------------------
# 명령 또는 옵션  | 역할
# ------------------------------------------------------------
# ./gradlew       | 현재 폴더의 Gradle Wrapper 실행
# --no-daemon     | 빌드가 끝난 뒤 계속 실행되는 Gradle 프로세스를 남기지 않음
# --max-workers=2 | 작업을 동시에 처리할 수 있는 Gradle 작업자 수를 최대 2개로 제한
# test            | H2 메모리 DB를 사용하는 자동 테스트 실행
# bootJar         | Spring Boot와 내장 Tomcat을 포함한 실행용 JAR 생성
# cp              | 빌드가 성공하면 생성한 JAR를 /workspace/app.jar로 복사함
#
# 첫 줄 끝의 역슬래시는 다음 줄까지 하나의 명령으로 이어서 처리하라는 뜻
# 실행용 JAR의 파일명은 Ex06에서 확인한 프로젝트 이름과 버전으로 결정됨
# settings.gradle의 rootProject.name이나 build.gradle의 version을 변경하면
# 아래 cp 명령에서 복사할 원본 파일명도 함께 변경해야 함
RUN ./gradlew --no-daemon --max-workers=2 test bootJar \
    && cp build/libs/chapter03-0.0.1-SNAPSHOT.jar /workspace/app.jar


# ============================================================
# 실행 환경 준비 및 완성된 JAR 복사
# ============================================================

# 두 번째 FROM부터 게시판 컨테이너에서 실제로 사용할 최종 이미지를 만듦
# 첫 번째 단계에서 컴파일을 마쳤으므로 실행에 필요한 JRE 17을 사용함
# 첫 단계의 소스, Gradle, 컴파일 도구는 새 이미지로 자동 복사되지 않음
FROM eclipse-temurin:17-jre-jammy

# 게시판을 실행할 이미지의 작업 폴더를 /app으로 지정함
WORKDIR /app

# --from=build는 첫 번째 FROM에서 이름을 붙인 빌드 단계를 가리킴
# 앞 단계에서 만든 실행용 JAR 하나만 최종 이미지에 복사함
#
# 원본 경로 | 빌드 단계의 /workspace/app.jar
# 복사 위치 | 실행 단계의 /app/app.jar
COPY --from=build /workspace/app.jar /app/app.jar


# ============================================================
# 게시판 실행 사용자, 내부 포트, 시작 명령 설정
# ============================================================

# 컨테이너 안에서 게시판 프로그램을 실행할 Linux 사용자와 그룹 지정
# 앞의 10001은 사용자 ID, 뒤의 10001은 그룹 ID를 의미함
# 관리자 권한 없이 게시판을 실행하며 MySQL의 boardapp 계정과는 별도로 관리함
USER 10001:10001

# 게시판의 내장 Tomcat이 컨테이너 안에서 사용할 포트를 표시함
# EXPOSE만으로 내 PC와 포트가 연결되지는 않으며 PC 쪽 연결은 compose.yaml의 ports에서 설정함
#
# 예를 들어 Ex11에서 브라우저로 게시판에 접속할 때
# 브라우저 | 내 PC의 127.0.0.1:8088로 접속
# Nginx    | 내부 80번 포트로 요청을 받아 app:8080으로 전달
EXPOSE 8080

# 컨테이너가 시작될 때 실행할 명령 지정
# 세 문자열을 차례로 읽으면 java -jar /app/app.jar가 됨
#
# RUN        | 이미지 빌드 시점에 테스트하고 게시판 JAR를 생성함
# ENTRYPOINT | 컨테이너 시작 시점에 완성된 게시판 JAR를 실행함
#
# Ex08에서는 Dockerfile 저장까지만 진행함
# Ex09_1을 추가한 뒤 docker compose config --services 결과에 app이 있는지 확인함
# app이 표시되면 docker compose build app으로 게시판 이미지를 생성함
ENTRYPOINT ["java","-jar","/app/app.jar"]
