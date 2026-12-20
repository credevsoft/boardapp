# Chapter03 · Windows에서 Spring Boot와 MySQL 직접 실행하기

## 0. 프로젝트 폴더에 .env 한 개 준비

`build.gradle`과 `compose.yaml`이 보이는 폴더에서 PowerShell을 엽니다. 기존 Docker DB가 있으면 그때 사용한 `.env`를 먼저 복사합니다. 아래 명령은 기존 파일을 유지합니다.

~~~powershell
if (-not (Test-Path .env)) { Copy-Item .env.example .env }
~~~

새 파일이면 `DB_USER=boardapp`, `WEB_PORT=8088`은 그대로 두고 `DB_PASSWORD`와 `DB_ROOT_PASSWORD`에 서로 다른 긴 영문·숫자 조합을 입력합니다. 파일은 UTF-8(BOM 없음)으로 저장합니다. 두 프로그램이 값을 같게 읽도록 따옴표, 역슬래시, 달러 기호, 앞뒤 공백과 같은 줄의 주석은 피합니다.

**수업 전에 사용할 DB를 한 번 선택합니다.** 이후 IntelliJ와 Docker를 전환할 때 파일을 다시 고칠 필요가 없습니다.

- **PC MySQL을 사용할 때** 아래 1절에서 DB를 준비합니다. PC 계정이 Docker와 같으면 추가 설정은 없습니다. 다르면 파일 맨 아래의 `LOCAL_DB_USER`, `LOCAL_DB_PASSWORD` 두 줄만 주석을 풀고 PC의 실제 값을 입력합니다. PC 포트가 3306이면 `LOCAL_DB_PORT`는 생략합니다. 사용하지 않는 항목을 빈 값으로 두지 말고 주석으로 둡니다.
- **같은 게시글을 두 방식에서 확인할 때** 파일에 `LOCAL_DB_PORT=3307`만 추가하고 다른 LOCAL 항목은 주석으로 둡니다. Docker Desktop을 켜고 `docker compose up -d --wait db`를 실행한 뒤 2절로 이동합니다. 이 경우 PC MySQL이나 계정 생성은 필요 없습니다. Docker의 DB를 중지한 경우 다시 시작해야 합니다.

## 1. Windows MySQL 준비

Workbench에서 로컬 MySQL의 기본 포트 `3306`으로 접속해 `sql/01-create-database.sql`을 실행합니다. 실습용 DB 이름은 `chapter03`입니다. `chapter02`는 그대로 둡니다.

`chapter03` 안에서 테이블 생성·변경과 데이터 조회·입력·수정·삭제 권한이 있는 계정을 사용합니다. 계정이 이미 있다면 다음 생성 단계는 건너뜁니다. 새 실습 계정이 필요한 경우에만 관리자 계정으로 아래 SQL의 비밀번호 자리를 직접 바꾸고 한 번 실행하세요.

~~~sql
-- Windows에 설치된 MySQL에서 사용할 로컬 계정 생성
-- 아래 따옴표 안의 문구를 새 실습용 비밀번호로 변경한 뒤 실행
CREATE USER 'boardapp'@'localhost' IDENTIFIED BY '여기에_새_비밀번호_입력';

-- chapter03에서만 테이블 생성과 변경, 데이터 조회와 입력 등에 필요한 권한 부여
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES
ON chapter03.* TO 'boardapp'@'localhost';
~~~

## 2. IntelliJ에서 게시판 실행

1. `build.gradle`이 있는 `chapter03-lecture` 폴더를 엽니다. Project SDK와 Gradle JVM을 JDK 17로 설정하고 Gradle 동기화를 기다립니다. 처음에는 인터넷 연결이 필요합니다.
2. **Run → Edit Configurations**에서 Spring Boot 또는 Application 실행 구성을 만들고 메인 클래스를 `com.bitstudy.chapter03.Chapter03Application`으로 지정합니다.
3. **Working directory**가 `build.gradle`이 있는 폴더인지 확인합니다. 일반적으로 `$PROJECT_DIR$`입니다. 별도 플러그인은 필요하지 않습니다.
4. **Environment variables**에 이전에 직접 넣은 `DB_USER`, `DB_PASSWORD`, `LOCAL_DB_*`, `SPRING_DATASOURCE_*`가 있다면 이 실행 구성에서 중복 지정을 해제합니다. 같은 키의 환경변수가 파일보다 우선합니다. .env를 수정하면 앱을 다시 실행합니다.
5. 앱 실행 후 [게시판 홈](http://localhost:8080/)을 엽니다. Workbench에서 스키마를 새로 고쳐 Hibernate가 만든 `users`, `posts`, `comments` 테이블을 확인합니다.

| 실행 환경 | MySQL 주소 | 브라우저 주소 |
|---|---|---|
| Windows에서 Spring Boot와 MySQL 직접 실행 | `localhost:3306` | `http://localhost:8080/` |
| IntelliJ에서 Docker DB 사용 | `localhost:3307` | `http://localhost:8080/` |
| Docker에서 전체 실행 | 앱에서 `db:3306`, PC의 Workbench에서 `127.0.0.1:3307` | `http://127.0.0.1:8088/` |

### Docker 전체 실행으로 전환

IntelliJ의 게시판을 중지한 뒤 같은 폴더에서 실행합니다. Compose는 app에 `db:3306`과 일반 계정 정보를 전달합니다. PC용 LOCAL 항목은 app에 전달하지 않습니다.

~~~powershell
docker compose config --quiet
docker compose up -d --build --wait
docker compose ps
~~~

**1045 오류가 다시 발생하면** Workbench에서 실제로 사용할 포트와 일반 계정으로 접속해 봅니다. PC는 3306, Docker는 3307입니다. 기존 MySQL의 비밀번호는 .env를 바꾸어도 변경되지 않습니다. PC에 계정이 없다면 1절을 참고합니다. 기존 Docker 볼륨은 삭제하지 말고 최초 설정을 확인합니다.

## 3. 게시판 데이터 준비

직접 가입하거나 예제 데이터를 넣어 실습합니다. 예제 SQL은 새 테이블에서 회원과 게시글 ID가 각각 1부터 시작할 때만 사용합니다. 회원가입 전에 [Ex12의 입력 순서](00-강의시작.md)에 맞춰 `sql/02-sample-data.sql`을 한 번 실행하면 회원 3명, 글 105개, 댓글 814개가 입력됩니다. 실습용 회원은 `test1@test.com`, `test2@test.com`, `test3@test.com`이고 공통 비밀번호는 `testtest`입니다.

## 4. PowerShell에서 통합 테스트와 빌드 실행

~~~powershell
# 이전 빌드 결과를 지우고 통합 테스트 실행 후 게시판 JAR 생성
.\gradlew.bat clean test bootJar
~~~

테스트는 별도 H2 메모리 DB와 임시 포트를 사용합니다. 실행 파일은 `build/libs/chapter03-0.0.1-SNAPSHOT.jar`입니다. Spring Boot 3.5.16, Gradle Wrapper 8.14.3, Java 17을 사용합니다.

## 5. 02에서 이어 볼 부분

02의 Ex08 게시판에서 사용했던 댓글 연동을 바탕으로 실습 번호와 단계별 중복 구현을 정리했습니다. 아래 경로를 각 컨트롤러와 연결해 보세요.

| 기능 | API 경로 |
|---|---|
| 회원가입과 인증 | `/api/users`, `/api/auth` 하위 경로 |
| 게시글 조회·등록·수정·삭제 | `/api/posts`, `/api/posts/{id}` |
| 댓글 목록과 등록 | `/api/posts/{postId}/comments` |
| 댓글 수정과 삭제 | `/api/comments/{commentId}` |

로그인 필터의 댓글 경로와 댓글 작성자에게 표시되는 수정 버튼을 함께 확인하세요. 외부에 공개하기 전에는 예제 계정을 제거하고 CSRF 방어, HTTPS, 보안 쿠키, DB 권한 및 스키마 변경 정책을 별도로 점검하세요.
