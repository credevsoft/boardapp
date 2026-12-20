package com.bitstudy.chapter03;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;


// ============================================================
// 게시판 서버 시작
// ============================================================

// IntelliJ에서 실행할 때와 Docker에서 실행 JAR를 구동할 때 모두 이 클래스에서 시작함
// @SpringBootApplication이 있는 패키지를 기준으로 하위 패키지의 Controller, Service 등을 찾음
@SpringBootApplication
public class Chapter03Application {

	// 자바 프로그램의 시작점인 main 메서드
	// 실행할 때 지정한 명령줄 인자를 args로 전달받음
	public static void main(String[] args) {

		// Spring Boot가 application.properties와 환경변수 등의 설정을 읽어 필요한 객체를 생성함
		// 이 프로젝트에서는 내장 Tomcat도 함께 실행함
		SpringApplication.run(Chapter03Application.class, args);
	}
}
