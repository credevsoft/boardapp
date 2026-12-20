package com.bitstudy.chapter03.controller;

import com.bitstudy.chapter03.dto.PostPageResponse;
import com.bitstudy.chapter03.dto.PostResponse;
import com.bitstudy.chapter03.dto.PostRequest;
import com.bitstudy.chapter03.service.PostService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


// ============================================================
// 게시글 API의 공통 경로
// ============================================================

// 요청 주소와 HTTP 메서드를 조합해 처리할 작업을 구분함
// ------------------------------------------------------------
// 경로           | GET       | POST      | PUT       | DELETE
// ------------------------------------------------------------
// /api/posts     | 목록 조회 | 글 등록   |           |
// /api/posts/7   | 상세 조회 |           | 7번 수정  | 7번 삭제
@RestController
@RequestMapping("/api/posts")
public class PostController {

    // 생성자로 전달받은 PostService에서 게시글 조회와 변경을 처리함
    private final PostService postService;
    public PostController(PostService postService) {
        this.postService = postService;
    }


    // ============================================================
    // 게시글 목록 조회와 검색 조건
    // ============================================================

    // 예를 들어 GET /api/posts?page=1&size=10은 두 번째 페이지의 글을 최대 10건 요청함
    @GetMapping
    public ResponseEntity<PostPageResponse> list(

            // 서버에서 페이지 번호는 0부터 시작하므로 화면의 2페이지는 1로 전달함
            @RequestParam(defaultValue = "0") int page,

            // 한 페이지에 표시할 글 수를 지정함. 생략하면 10건씩 조회
            @RequestParam(defaultValue = "10") int size,

            // 검색어를 생략하면 빈 문자열을 사용함
            @RequestParam(defaultValue = "") String keyword,

            // all은 제목 또는 본문, title은 제목, content는 본문에서 검색함
            @RequestParam(defaultValue = "all") String searchType,

            // latest는 최신순, oldest는 오래된 순으로 조회함
            @RequestParam(defaultValue = "latest") String sort
    ) {

        // 현재 페이지의 글 목록과 전체 페이지 정보를 HTTP 200으로 반환함
        return ResponseEntity.ok(postService.list(page, size, keyword, searchType, sort));
    }


    // ============================================================
    // 게시글 한 건 조회
    // ============================================================

    // GET /api/posts/7을 요청하면 @PathVariable이 경로의 7을 Long 타입의 bno에 할당함
    @GetMapping("/{bno}")
    public ResponseEntity<PostResponse> get(@PathVariable Long bno) {
        return ResponseEntity.ok(
                postService.get(bno)
        );
    }


    // ============================================================
    // 새 게시글 등록
    // ============================================================

    // 제목과 본문은 요청에서 읽고 작성자 번호는 로그인 세션에서 확인함
    @PostMapping
    public ResponseEntity<PostResponse> create(

            // @RequestBody로 JSON을 PostRequest로 변환하고 @Valid로 입력값 검사
            @Valid @RequestBody PostRequest req,

            // 로그인한 회원 번호를 확인하기 위해 HTTP 요청을 전달받음
            HttpServletRequest request
            ) {

        // 글을 저장하면 새 글 번호가 포함된 응답과 HTTP 201을 반환함
        return ResponseEntity
                .status(201)
                .body(postService.create(req, login(request)));
    }


    // ============================================================
    // 기존 게시글 수정
    // ============================================================

    // 수정할 글 번호, 제목과 본문, 로그인한 회원 번호를 서비스에 전달함
    // 서비스에서 작성자를 확인하고 변경한 글을 반환함
    @PutMapping("/{bno}")
    public ResponseEntity<PostResponse> edit(
            @Valid @RequestBody PostRequest req,
            HttpServletRequest request,
            @PathVariable Long bno
    ) {
        return ResponseEntity.ok(
            postService.edit(bno,req, login(request))
        );
    }


    // ============================================================
    // 게시글 삭제
    // ============================================================

    // 해당 글의 작성자만 삭제할 수 있음. 삭제가 완료되면 본문 없이 HTTP 204를 반환함
    @DeleteMapping("/{bno}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable Long bno,
            HttpServletRequest request
    ) {
        postService.delete(bno, login(request));
    }

    // 로그인 필터에서 확인한 기존 세션의 회원 번호를 꺼내는 공통 메서드
    // 등록, 수정, 삭제 요청에서 사용함
    private Long login(HttpServletRequest request) {
        return (Long) request.getSession(false).getAttribute("LOGIN_USER_ID");
    }
}
