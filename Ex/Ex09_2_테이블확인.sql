-- 자료 경로    chapter03-lecture/Ex/Ex09_2_테이블확인.sql
-- 실행 위치    MySQL Workbench · Ex05에서 사용한 연결의 SQL 탭
-- 접속 대상    127.0.0.1:3307 (기본값) / chapter03
-- 학생용       별도 파일 생성 없이 아래 SQL을 복사해 실행

-- ============================================================
-- Ex09_2. Spring Boot 실행 후 테이블 확인
-- ============================================================

-- docker compose ps에서 db와 app이 모두 healthy인지 확인함
-- Ex05에서 사용한 Workbench 연결을 열고 chapter03 DB를 선택함
-- 기본 접속 주소는 127.0.0.1:3307이며 아래 명령은 모두 같은 연결에서 실행함
USE chapter03;

-- Ex05에서 확인한 테이블 목록과 비교함
-- Ex01의 spring.jpa.hibernate.ddl-auto=update 설정에 따라
-- 앱이 시작될 때 Hibernate가 Entity와 DB 구조를 비교해 누락된 테이블을 생성함
--
-- users    | 회원
-- posts    | 게시글
-- comments | 댓글
SHOW TABLES;


-- ============================================================
-- Ex12 예제 데이터를 입력할 수 있는지 확인
-- ============================================================

-- 첫 번째 조건은 세 테이블의 행 수가 모두 0인 상태임
-- 각 테이블에서 COUNT(*)로 행 수를 구하고 세 결과를 한 행에 표시함
-- 한 곳이라도 데이터가 남아 있으면 Ex12의 예제 데이터 입력을 건너뜀
SELECT (SELECT COUNT(*) FROM users) AS users_count,
       (SELECT COUNT(*) FROM posts) AS posts_count,
       (SELECT COUNT(*) FROM comments) AS comments_count;

-- 두 번째 조건을 확인하기 전에 현재 연결에서 통계 캐시 사용을 끔
-- 기존 통계가 남아 있으면 다음 ID가 이전 값으로 보일 수 있음
-- SESSION으로 설정했으므로 바로 아래 조회도 같은 연결에서 실행해야 함
SET SESSION information_schema_stats_expiry = 0;

-- 두 번째 조건은 자동으로 발급할 다음 ID가 처음 값인 1인 상태임
-- information_schema.TABLES | MySQL이 관리하는 테이블 정보
-- TABLE_SCHEMA              | 테이블이 속한 DB 이름
-- TABLE_NAME                | 테이블 이름
-- AUTO_INCREMENT            | 새 행을 입력할 때 자동으로 배정할 다음 번호
--
-- 예를 들어 회원 1명을 등록한 뒤 삭제하면 행 수는 0이어도 다음 회원 번호가 2일 수 있음
-- 입력 도중 ROLLBACK으로 취소해도 이미 발급한 번호는 되돌아가지 않을 수 있음
-- Ex12의 예제 글과 댓글은 회원 번호와 게시글 번호가 1부터 시작한다고 가정함
-- 세 테이블이 새로 만들어진 상태이고 행 수가 모두 0, 다음 ID가 모두 1일 때만 입력함
SELECT TABLE_NAME, AUTO_INCREMENT
FROM information_schema.TABLES
WHERE TABLE_SCHEMA = 'chapter03'
  AND TABLE_NAME IN ('users', 'posts', 'comments')
ORDER BY TABLE_NAME;
