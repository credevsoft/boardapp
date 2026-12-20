-- ============================================================
-- Windows에 설치한 MySQL에 chapter03 DB 만들기
-- ============================================================

-- IntelliJ에서 Spring Boot를 실행하고 PC에 설치한 MySQL을 사용할 때 필요한 파일
-- Workbench에서 DB 생성 권한이 있는 계정으로 PC의 MySQL에 접속한 뒤 실행함
--
-- ------------------------------------------------------------
-- 실행 환경            | Workbench 접속 주소 | DB 생성 방법
-- ------------------------------------------------------------
-- PC에 설치한 MySQL    | 127.0.0.1:3306      | 아래 CREATE DATABASE 실행
-- Docker의 MySQL       | 127.0.0.1:3307      | Ex04에서 MYSQL_DATABASE로 자동 생성
--
-- 위 포트는 수업 기본값임
-- Docker 실습에서는 빈 볼륨을 처음 초기화할 때 DB가 생성되므로 이 파일을 건너뜀

-- CREATE DATABASE     | 데이터베이스 생성
-- IF NOT EXISTS       | 같은 이름의 DB가 이미 있으면 기존 DB와 설정을 그대로 유지함
-- CHARACTER SET       | 저장할 문자의 집합을 지정함. utf8mb4는 한글과 이모지를 지원함
-- COLLATE             | 문자 비교와 정렬 기준을 지정함. 이름 끝의 ci는 대소문자를 구분하지 않는다는 뜻임
--
-- 아래 명령은 DB만 생성함. boardapp 계정과 접근 권한은 PC의 MySQL에 별도로 설정해야 함
-- Spring Boot가 이 DB에 연결되면 Hibernate가 Entity를 기준으로 필요한 테이블을 생성함
CREATE DATABASE IF NOT EXISTS chapter03 CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
