package com.bitstudy.chapter03;

import com.bitstudy.chapter03.repository.CommentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.web.servlet.context.ServletWebServerApplicationContext;
import java.net.CookieManager;
import java.net.URI;
import java.net.http.*;
import static org.junit.jupiter.api.Assertions.*;


// ============================================================
// 게시판 통합 테스트
// ============================================================

// 테스트 코드가 실제 HTTP 요청을 보내 화면에서 사용하는 API의 동작을 확인함
// 회원가입부터 로그인, 게시글과 댓글 작성, 수정, 삭제, 로그아웃 순서로 실행함
class BoardIntegrationTest {

    // 같은 HttpClient가 CookieManager에 세션 쿠키를 보관해 다음 요청에서도 로그인 상태를 유지함
    private final HttpClient client = HttpClient.newBuilder().cookieHandler(new CookieManager()).build();
    private String base;

    // HTTP 메서드, 경로, JSON 본문, 예상 상태 코드를 전달받는 공통 요청 메서드
    private String send(String method, String path, String json, int status) throws Exception {
        var request = HttpRequest.newBuilder(URI.create(base + path))
                .header("Content-Type", "application/json")
                .method(method, HttpRequest.BodyPublishers.ofString(json)).build();
        var response = client.send(request, HttpResponse.BodyHandlers.ofString());

        // 예상한 HTTP 상태 코드와 실제 응답이 다르면 테스트가 실패함
        // 실패한 요청을 구분할 수 있도록 메서드, 경로, 응답 본문을 함께 표시함
        assertEquals(status, response.statusCode(), method + " " + path + " " + response.body());
        return response.body();
    }


    // ============================================================
    // 테스트 전용 서버와 데이터베이스 설정
    // ============================================================

    // JUnit이 @Test가 붙은 boardLifecycle()을 테스트 메서드로 실행함
    @Test
    void boardLifecycle() throws Exception {

        // H2 메모리 DB를 MySQL 호환 모드로 사용하므로 실제 MySQL을 실행하지 않아도 됨
        // create-drop으로 테스트에 필요한 테이블을 만들고 종료할 때 제거함
        // 이 테스트의 확인 범위에는 Docker 네트워크와 실제 MySQL 연결이 포함되지 않음
        try (var context = (ServletWebServerApplicationContext) SpringApplication.run(
                Chapter03Application.class, "--server.port=0", "--server.address=127.0.0.1",
                "--spring.datasource.url=jdbc:h2:mem:board;MODE=MySQL",
                "--spring.datasource.username=sa", "--spring.datasource.password=",
                "--spring.jpa.hibernate.ddl-auto=create-drop", "--spring.jpa.show-sql=false",
                "--server.servlet.session.cookie.secure=false")) {

            // server.port를 0으로 지정했으므로 서버가 시작된 뒤 실제 할당된 포트 번호를 읽어 요청 주소를 구성함
            base = "http://127.0.0.1:" + context.getWebServer().getPort();


            // ============================================================
            // 로그인 전후의 응답 확인
            // ============================================================

            // 로그인 전 첫 화면은 HTTP 200, 게시글 목록과 댓글 삭제 요청은 HTTP 401을 예상함
            send("GET", "/", "", 200);
            send("GET", "/api/posts", "", 401);
            send("DELETE", "/api/comments/1", "", 401);

            // 테스트용 회원을 새로 등록한 뒤 같은 이메일과 비밀번호로 로그인함
            String login = "{\"email\":\"student@example.com\",\"password\":\"testtest\"}";
            send("POST", "/api/users", "{\"name\":\"학생\"," + login.substring(1), 201);
            send("POST", "/api/auth/login", login, 200);


            // ============================================================
            // 게시글과 댓글의 등록, 수정, 조회
            // ============================================================

            // 빈 DB에서 첫 글을 등록하고 제목을 수정함
            // 수정한 제목에 포함된 Spring을 소문자 spring으로도 검색할 수 있는지 확인함
            String post = "{\"title\":\"수업 실습\",\"content\":\"게시글 내용\"}";
            send("POST", "/api/posts", post, 201);
            send("PUT", "/api/posts/1", post.replace("수업", "Spring"), 200);
            assertTrue(send("GET", "/api/posts?keyword=spring", "", 200).contains("Spring"));

            // 1번 글에 댓글을 등록하고 내용을 수정한 뒤 댓글 목록에 수정 내용이 반영됐는지 확인함
            String comment = "{\"content\":\"댓글 등록\"}";
            send("POST", "/api/posts/1/comments", comment, 201);
            send("PUT", "/api/comments/1", comment.replace("등록", "수정"), 200);
            assertTrue(send("GET", "/api/posts/1/comments", "", 200).contains("댓글 수정"));


            // ============================================================
            // 게시글과 댓글의 삭제 결과 및 로그아웃 확인
            // ============================================================

            // 첫 번째 댓글은 직접 삭제하고 새 댓글을 하나 더 등록해 원글 삭제 시의 동작을 확인함
            send("DELETE", "/api/comments/1", "", 204);
            send("POST", "/api/posts/1/comments", comment, 201);

            // 댓글이 있는 게시글을 삭제한 뒤 댓글이 0건인지 확인함
            // 삭제된 게시글을 다시 조회하면 HTTP 404가 반환되어야 함
            send("DELETE", "/api/posts/1", "", 204);
            assertEquals(0, context.getBean(CommentRepository.class).count());
            send("GET", "/api/posts/1", "", 404);

            // 로그아웃 후 같은 클라이언트로 게시글 목록을 다시 요청하면 HTTP 401이 반환되어야 함
            send("POST", "/api/auth/logout", "", 204);
            send("GET", "/api/posts", "", 401);
        }
    }
}
