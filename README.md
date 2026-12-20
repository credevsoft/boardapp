# Chapter03 · Docker로 게시판 실행하기 

## 강사용 03에서 실행 방식을 바꿀 때

기존에 쓰던 `.env`를 `build.gradle` 옆에 복사합니다. 처음이라면 아래 2절에서 한 번만 만듭니다. [IntelliJ 실행 안내](README-local.md)에서 사용할 DB를 먼저 확인하세요.

| 실행할 프로그램 | 준비할 MySQL | 접속 주소 |
|---|---|---|
| IntelliJ에서 Chapter03Application 실행 | PC의 chapter03과 계정 준비 | http://localhost:8080/ |
| IntelliJ에서 같은 클래스를 실행하고 Docker의 DB만 사용 | .env에 LOCAL_DB_PORT=3307 추가 후 `docker compose up -d --wait db` | http://localhost:8080/ |
| Docker에서 전체 실행 | `docker compose up -d --build --wait` | http://127.0.0.1:8088/ |

두 번째와 세 번째 방법은 같은 Docker 볼륨을 사용합니다. 첫 번째 방법은 PC의 별도 DB를 사용합니다. 학생용 원본 ZIP에는 이번 강사용 변경이 포함되지 않습니다.

02에서 만든 회원가입, 세션 로그인, 게시글·댓글, 검색, 정렬과 페이징을 한 프로젝트에 담았습니다. Spring Boot가 HTML·CSS·JavaScript와 API를 제공하고 Nginx가 브라우저 요청을 전달합니다. 파일 업로드와 S3 연동은 포함하지 않습니다.

[강사용 화면 열기](Ex/Ex00_1_Docker.html) · [코드 전체 보기](compose.yaml)

수업을 진행하려면 [00-강의시작.md](00-강의시작.md)를, Docker 없이 실행하려면 [README-local.md](README-local.md)를 여세요. 아래 모든 Compose 명령은 프로젝트 루트의 **`compose.yaml` 하나**를 사용합니다.

**학생용 수업**에서는 `chapter03.zip`을 풀고 `build.gradle`이 들어 있는 `chapter03` 폴더를 엽니다. [Ex 순서 안내](00-강의시작.md)를 따라가세요. 이 문서의 전체 실행 절차와 자동 생성 스크립트는 강사용 완성본에서만 사용합니다.

## 1. 압축을 풀고 기존 실습 확인하기

1. 압축을 새 위치에 풉니다. VS Code나 IntelliJ에서 `compose.yaml`이 있는 `chapter03-lecture` 폴더를 열고 PowerShell 터미널을 실행합니다.
2. Docker Desktop을 Linux 컨테이너 모드로 실행합니다. 처음에는 이미지와 Gradle 의존성을 내려받을 인터넷 연결이 필요합니다. Docker로 수업할 때는 IDE에서 Spring Boot를 따로 실행할 필요가 없습니다.
3. **이전 03의 DB를 이어 쓸 때**는 해당 DB를 초기화할 때 사용한 `.env`를 새 폴더의 `compose.yaml` 옆에 복사합니다. 이전 폴더가 실행 중이면 그 폴더에서 먼저 `docker compose down`으로 종료합니다. 볼륨 삭제 옵션은 사용하지 마세요.
4. **새 DB를 따로 만들 때**는 아래 선택 명령을 먼저 실행합니다. 프로젝트 이름이 기본값 `chapter03-instructor`로 같으면 폴더를 바꿔도 기존 볼륨을 공유합니다. 기존 볼륨이 없으면 이 명령을 생략하세요.

~~~powershell
# 이전 DB를 남겨 둔 채 다른 이름의 실습 프로젝트를 시작할 때만 사용
# 현재 PowerShell 창에 적용되는 값이므로 다음 수업에서도 같은 이름으로 지정
$env:COMPOSE_PROJECT_NAME = 'chapter03lesson'
~~~

여러 프로젝트를 동시에 실행하면 포트도 겹칩니다. 한 번에 하나씩 실행하는 편이 간단합니다. PC에 설치한 기존 MySQL 데이터가 컨테이너로 자동 이전되지는 않습니다.

## 2. .env 준비와 전체 실행

ZIP에는 `.env.example`이 있습니다. 실제 비밀번호를 저장한 `.env`는 각자 PC에서 관리합니다. 기존 볼륨을 쓸 때는 해당 계정과 비밀번호를 유지하세요. 빈 볼륨으로 처음 시작할 때는 아래 방법 중 하나만 선택합니다.

- **직접 입력**하려면 `.env.example`을 `.env`로 복사하고 `DB_PASSWORD`와 `DB_ROOT_PASSWORD`에 서로 다른 긴 임의의 영숫자를 입력합니다. 기본 계정은 `boardapp`, 웹 포트는 `8088`입니다.
- **강사용 완성본에서 자동 생성**하려면 복사하기 전에 아래 명령을 실행합니다. 빈 파일이라도 `.env`가 이미 있으면 덮어쓰지 않습니다. 스크립트 실행이 제한되면 직접 입력하세요.

~~~powershell
# 강사용 폴더에서 처음 실행할 때만 비밀번호를 자동으로 생성해 .env에 저장
powershell.exe -NoProfile -File .\scripts\init-env.ps1
~~~

아래 명령은 `.env`를 준비한 후 실행합니다. 수업에서 DB만 먼저 보여 주려면 [강사 진행표](00-강의시작.md)의 단계별 실행 순서를 따르세요.

~~~powershell
# Docker 클라이언트와 서버가 모두 응답하는지 확인
docker version

# 설치한 Compose 버전 확인
docker compose version

# 설정값을 화면에 출력하지 않고 문법과 필수 환경변수 검사
docker compose config --quiet

# 게시판 이미지 빌드 후 세 서비스를 백그라운드로 실행하고 준비될 때까지 대기
docker compose up -d --build --wait

# db, app, nginx가 모두 healthy 상태인지 확인
docker compose ps

# 현재 연결된 PC 주소와 포트로 기본 브라우저 실행
Start-Process ("http://{0}/" -f (docker compose port nginx 80))
~~~

## 3. Workbench 연결과 포트 구분

**DB만 먼저 확인하려면** `.env`를 준비한 뒤 `docker compose up -d --wait db`를 실행합니다. 전체 실행을 이미 마쳤다면 바로 Workbench를 여세요.

| 접속하는 쪽 | 접속 대상 | 주소 | 포트 |
|---|---|---|---|
| Windows Workbench | Docker의 MySQL | `127.0.0.1` | `3307` |
| Windows Workbench | Windows에 설치한 기존 MySQL | `127.0.0.1` | `3306` 기본값 |
| Spring Boot 컨테이너 | Docker의 MySQL | `db` | `3306` |
| 브라우저 | Nginx | `127.0.0.1` | `8088` 기본값 |
| Nginx 컨테이너 | Spring Boot | `app` | `8080` |

1. Workbench에서 **MySQL Connections** 옆의 **+**를 눌러 새 연결을 만듭니다. 이름은 `03 Docker MySQL`처럼 기존 연결과 구분되게 지정합니다.
2. **Standard (TCP/IP)**를 선택하고 **Hostname**에 `127.0.0.1`, **Port**에 `3307`, **Username**에 `boardapp`을 입력합니다. 계정 이름을 변경했다면 `DB_USER` 값을 사용합니다.
3. **Test Connection**을 누르고 `.env`의 `DB_PASSWORD` 값으로 접속합니다. **SCHEMAS**를 새로 고쳐 `chapter03`을 확인합니다.
4. 처음 만든 볼륨에서는 `db`가 데이터베이스와 계정을 만들고 `app`을 시작할 때 Hibernate가 `users`, `posts`, `comments`를 만듭니다. 새 볼륨에서 DB만 켠 직후에 이 세 테이블이 보이지 않는 것은 정상입니다.

`compose.yaml`의 `db.ports`에서 `127.0.0.1:3307:3306`을 확인할 수 있습니다. 앱이 읽는 주소는 `SPRING_DATASOURCE_URL`로 전달합니다. Docker에서는 `sql/01-create-database.sql`을 실행하지 않습니다.

## 4. 예제 데이터와 게시판 실습

- **예제 데이터**는 앱이 새로운 테이블을 만든 직후, 회원가입 전에만 사용합니다. 회원과 글의 첫 ID가 각각 1인 새 DB에서 `sql/02-sample-data.sql`을 한 번만 사용합니다. Ex12에 따라 입력, 건수 확인, 확정을 나눠서 실행하세요. 이미 사용한 DB라면 건너뜁니다.
- 결과가 회원 3명, 게시글 105개, 댓글 814개인지 확인합니다. 로컬 수업용 회원 `test1@test.com`의 비밀번호는 `testtest`입니다. MySQL의 `boardapp` 계정과 용도가 다릅니다.
- 로그아웃 상태에서 게시판에 들어가 로그인 화면으로 이동하는지 확인합니다. 로그인 후 게시글과 댓글을 작성하고 수정합니다. 제목으로 검색하고 다른 브라우저에서 다른 회원으로 접속해 수정·삭제 버튼이 보이는지 비교합니다.
- `docker compose down` 후 `docker compose up -d --wait`로 다시 실행합니다. 재로그인 후 글이 남았는지 확인합니다. 글을 삭제하면 연결된 댓글도 삭제되는지 살펴보세요.

## 5. 문제 해결

| 현상 | 확인할 내용 |
|---|---|
| `Set DB_PASSWORD in .env` 또는 `Set DB_ROOT_PASSWORD in .env` | `.env`가 `compose.yaml`과 같은 폴더에 있고 두 비밀번호가 채워져 있는지 확인합니다. Windows에서 파일명이 `.env.txt`인지도 살펴보세요. |
| DB가 `unhealthy` | 기존 볼륨을 처음 만들 때 사용한 계정과 비밀번호를 확인합니다. `.env`를 바꿔도 기존 DB의 비밀번호는 자동 변경되지 않습니다. |
| Workbench 포트 충돌 | `db.ports`의 가운데 숫자만 3308 등으로 바꾸고 `docker compose up -d --wait db`를 실행합니다. Workbench 포트도 맞춥니다. 컨테이너의 3306은 유지합니다. |
| 8088 포트 충돌 | `.env`의 `WEB_PORT`를 8089 등으로 바꾸고 전체 실행 명령을 다시 실행합니다. |
| 앱 빌드 실패 | Docker Desktop의 메모리와 네트워크를 확인합니다. `docker compose --progress plain build app`으로 빌드 로그를 봅니다. |
| 502 응답 | `app` 상태와 `nginx/default.conf`의 `app:8080`을 확인합니다. |

~~~powershell
# 각 서비스의 마지막 로그 80줄 조회. 화면을 공유하기 전에 민감한 값이 있는지 확인
docker compose logs --tail=80 db app nginx

# MySQL의 3306 포트와 연결된 PC 주소 및 포트 확인
docker compose port db 3306

# 실행 중인 Nginx 컨테이너에서 설정 파일 문법 검사
docker compose exec nginx nginx -t

# 수업 종료 후 컨테이너와 네트워크 제거. DB 볼륨을 남기기 위해 -v 옵션은 생략
docker compose down
~~~

## 6. 프로젝트에서 찾아볼 파일

| 파일 | 수업에서 보여 줄 부분 |
|---|---|
| `src`, `build.gradle`, `settings.gradle` | 게시판 구현, 테스트, 실행 JAR 이름과 버전 |
| `gradle/wrapper`, `gradlew`, `gradlew.bat` | 프로젝트에 지정된 Gradle 버전을 실행하는 과정 |
| `.env.example`, `scripts/init-env.ps1`, `scripts/init-env.sh` | 계정·비밀번호·웹 포트 설정과 자동 생성 |
| `.gitignore`, `.gitattributes`, `.dockerignore` | 비밀 파일 제외, 운영체제별 줄바꿈, 이미지 빌드에 전달할 파일 선택 |
| `Dockerfile` | JDK 17에서 테스트와 빌드를 진행하고 JRE 17에서 일반 사용자로 앱 실행 |
| `compose.yaml` | Workbench 연결, 서비스 준비 순서, 내부 주소, 웹 포트, DB 볼륨 |
| `nginx/default.conf` | HTML과 API 요청을 Spring Boot에 전달 |
| `sql` | Windows 로컬 DB 준비, 선택 실습용 예제 데이터 입력 |

노션 1-7의 `compose.yml`에 해당하는 파일은 여기서 `compose.yaml`이고, `nginx-compose.conf`에 해당하는 파일은 `nginx/default.conf`입니다. DB 이름은 `chapter03`입니다. 별도 `DB_URL` 입력이나 수동 JAR 빌드는 필요하지 않습니다.

## 7. EC2 비공개 시연

Docker Engine, Compose 플러그인, OpenSSL을 준비한 Linux 서버에 개인 PC의 `.env`를 제외하고 프로젝트를 옮깁니다. 서버에서 Workbench를 사용하지 않으면 서버 복사본의 `db` 아래 `ports` 항목과 그 아래 포트 매핑 한 줄을 함께 제거해도 됩니다. 앱은 계속 `db:3306`으로 접속합니다.

~~~sh
# 새 서버에서 처음 실행할 때 서버 전용 .env 파일 생성
sh scripts/init-env.sh

# 비밀번호를 화면에 출력하지 않고 설정 검사
docker compose config --quiet

# 서버에서 이미지를 빌드하고 세 서비스가 준비될 때까지 대기
docker compose up -d --build --wait

# 세 컨테이너의 실행 상태와 준비 상태 확인
docker compose ps
~~~

개인 PC의 PowerShell에서 키 경로, 계정, 서버 주소를 실습 환경에 맞춰 아래 명령을 실행합니다. 서버에서 웹 기본 포트 8088을 사용하는 예입니다. 터널을 연 상태로 PC에서 [비공개 실습 화면](http://127.0.0.1:18088/)을 엽니다.

~~~powershell
# PC의 18088 포트로 보낸 요청을 SSH 연결을 통해 EC2의 8088 포트로 전달
ssh -i ".\class.pem" -N -L 127.0.0.1:18088:127.0.0.1:8088 ubuntu@YOUR_EC2_HOST
~~~

SSH는 실습자 IP에만 허용합니다. 이 시연을 위해 3306, 3307, 8088을 인터넷에 개방할 필요가 없습니다. 개인 키와 실제 `.env`를 프로젝트에 넣어 공유하지 마세요. 공개 서비스로 전환하려면 예제 계정 제거, HTTPS, CSRF 방어, DB 권한과 스키마 관리 정책을 별도로 검토해야 합니다. 수업이 끝나면 비용이 발생하는 AWS 자원을 확인하세요.
