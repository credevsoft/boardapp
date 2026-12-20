package com.bitstudy.chapter03.controller;

import com.bitstudy.chapter03.dto.CommentRequest;
import com.bitstudy.chapter03.dto.CommentResponse;
import com.bitstudy.chapter03.service.CommentService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


// ============================================================
// 댓글 API의 요청 경로
// ============================================================

// 목록과 등록은 게시글 번호, 수정과 삭제는 댓글 번호를 사용함
// ------------------------------------------------------------
// 요청 경로               | 사용할 번호    | 처리할 작업
// ------------------------------------------------------------
// /api/posts/7/comments   | 게시글 번호 7  | 댓글 목록 조회, 등록
// /api/comments/15        | 댓글 번호 15   | 댓글 수정, 삭제
@RestController
@RequestMapping("/api")
public class CommentController {

    // 생성자로 전달받은 CommentService에 댓글 처리를 맡김
    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }


    // ============================================================
    // 게시글에 달린 댓글 목록 조회
    // ============================================================

    // GET /api/posts/7/comments에서 경로 변수 postId에는 7이 들어감
    @GetMapping("/posts/{postId}/comments")
    public List<CommentResponse> list(@PathVariable Long postId) {
        return commentService.list(postId);
    }


    // ============================================================
    // 댓글 등록
    // ============================================================

    // 게시글 번호는 URL에서 읽고 댓글 내용은 요청 본문의 JSON에서 읽어 검증함
    @PostMapping("/posts/{postId}/comments")
    public ResponseEntity<CommentResponse> create(
            @PathVariable Long postId,
            @Valid @RequestBody CommentRequest request,
            HttpServletRequest http
    ) {

        // 로그인 필터를 통과한 요청의 세션에서 댓글을 작성할 회원 번호를 조회함
        Long userId = (Long) http.getSession(false).getAttribute("LOGIN_USER_ID");

        // 게시글 번호, 댓글 내용, 회원 번호를 서비스에 전달함
        // 저장한 댓글 정보를 HTTP 201과 함께 반환함
        return ResponseEntity
                .status(201)
                .body(commentService.create(postId, request, userId));
    }


    // ============================================================
    // 댓글 수정
    // ============================================================

    // PUT /api/comments/15에서 경로 변수 commentId에는 수정할 댓글 번호 15가 들어감
    @PutMapping("/comments/{commentId}")
    public CommentResponse edit(
            @PathVariable Long commentId,
            @Valid @RequestBody CommentRequest request,

            // 세션에 저장된 회원 번호를 읽기 위해 현재 HTTP 요청을 전달받음
            HttpServletRequest http
    ) {
        Long userId = (Long) http.getSession(false).getAttribute("LOGIN_USER_ID");

        // 서비스에서 댓글 작성자와 로그인한 회원이 일치하는지 확인한 뒤 수정 결과를 반환함
        return commentService.edit(commentId,request, userId);
    }


    // ============================================================
    // 댓글 삭제
    // ============================================================

    // DELETE 요청을 정상 처리하면 응답 본문 없이 HTTP 204를 보냄
    @ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT)
    @DeleteMapping("/comments/{commentId}")
    public void delete(
            @PathVariable Long commentId,
            HttpServletRequest http) {

        // 댓글 번호와 로그인한 회원 번호를 함께 전달함
        // 실제 작성자 확인과 삭제는 CommentService.delete에서 처리함
        Long userId = (Long) http.getSession(false).getAttribute("LOGIN_USER_ID");

        commentService.delete(commentId, userId);
    }
}
