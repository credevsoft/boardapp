package com.bitstudy.chapter03.service;

import com.bitstudy.chapter03.dto.CommentRequest;
import com.bitstudy.chapter03.dto.CommentResponse;
import com.bitstudy.chapter03.entity.User;
import com.bitstudy.chapter03.entity.Post;
import com.bitstudy.chapter03.entity.Comment;
import com.bitstudy.chapter03.exception.ApiException;
import com.bitstudy.chapter03.repository.UserRepository;
import com.bitstudy.chapter03.repository.PostRepository;
import com.bitstudy.chapter03.repository.CommentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


// ============================================================
// 댓글 처리에 필요한 저장소
// ============================================================

// 댓글을 등록하려면 댓글 내용뿐 아니라 댓글이 달릴 게시글과 댓글 작성자도 필요함
// 각 엔티티에 해당하는 저장소를 생성자를 통해 전달받음
@Service
public class CommentService {

    // 댓글 목록 조회와 댓글 등록, 수정, 삭제에 사용
    private final CommentRepository commentRepository;

    // 댓글이 달릴 게시글 조회에 사용
    private final PostRepository postRepository;

    // 댓글을 작성할 회원 조회에 사용
    private final UserRepository userRepository;

    public CommentService(CommentRepository commentRepository, PostRepository postRepository, UserRepository userRepository) {
        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
        this.userRepository = userRepository;
    }


    // ============================================================
    // 특정 게시글의 댓글 목록 조회
    // ============================================================

    // 조회용 트랜잭션 안에서 댓글과 작성자 정보를 읽어 응답 객체로 변환함
    @Transactional(readOnly = true)
    public List<CommentResponse> list(Long postId) {

        // 댓글이 없는 게시글과 삭제된 게시글을 구분하기 위해 게시글을 먼저 조회함
        // 게시글이 있으면 댓글이 없어도 빈 목록을 반환할 수 있음
        post(postId);

        // 최근에 등록한 댓글부터 조회함. 작성 시각이 같으면 댓글 번호가 큰 순서로 정렬함
        // stream의 map으로 각 댓글을 CommentResponse로 변환한 뒤 toList()로 목록을 만듦
        return commentRepository.findByPostIdOrderByCreatedAtDescIdDesc(postId)
                .stream()
                .map(CommentResponse::from)
                .toList();
    }

    // 게시글 번호로 원글을 조회하는 공통 메서드
    // 해당 글이 없으면 POST_NOT_FOUND 예외를 던져 HTTP 404로 처리함
    private Post post(Long bno) {
        return postRepository.findById(bno)
                .orElseThrow(
                        ()-> new ApiException(
                                HttpStatus.NOT_FOUND,
                                "POST_NOT_FOUND",
                                "게시글을 찾을 수 없습니다."
                        )
                );
    }


    // ============================================================
    // 댓글 등록
    // ============================================================

    // 회원 조회, 게시글 조회, 댓글 저장을 하나의 트랜잭션 안에서 처리함
    @Transactional
    public CommentResponse create(
            Long postId,
            CommentRequest request,
            Long userId
    ) {

        // 세션에서 확인한 회원 번호로 댓글 작성자를 조회함
        // 해당 회원이 존재하지 않으면 HTTP 401로 처리함
        User user = userRepository.findById(userId)
                .orElseThrow(
                        ()-> new ApiException(
                                HttpStatus.UNAUTHORIZED,
                                "AUTH_REQUIRED",
                                "회원 없음"
                        )
                );

        // 입력한 댓글 내용에 대상 게시글과 작성자 객체를 연결해 저장함
        Comment saved = commentRepository.save(
                new Comment(
                        request.content(),
                        post(postId),
                        user
                )
        );

        // 저장할 때 부여된 댓글 번호와 작성자 정보를 응답에 포함함
        return CommentResponse.from(saved);
    }


    // ============================================================
    // 댓글 수정
    // ============================================================

    // 수정할 댓글 번호로 엔티티를 조회함. 댓글이 없으면 HTTP 404로 처리함
    @Transactional
    public CommentResponse edit(
            Long commentId,
            CommentRequest request,
            Long userId) {

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(
                        ()-> new ApiException(
                                HttpStatus.NOT_FOUND,
                                "COMMENT_NOT_FOUND",
                                "댓글을 찾을 수 없다."
                        )
                );

        // 댓글 작성자의 회원 번호와 로그인한 회원 번호를 비교함
        // 두 번호가 다르면 수정을 중단하고 HTTP 403으로 처리함
        if(!comment.getUser().getId().equals(userId)) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "NOT_OWNER",
                    "작성자만 수정 가능"
            );
        }

        // 조회한 댓글 엔티티에서 내용만 변경함
        comment.edit(request.content());

        // flush는 현재 변경 사항을 DB에 반영함
        // 이때 수정일도 갱신되며 변경 내용은 트랜잭션이 커밋될 때 확정됨
        commentRepository.flush();

        // 수정된 내용과 수정일을 포함한 댓글 정보를 반환함
        return CommentResponse.from(comment);
    }


    // ============================================================
    // 댓글 삭제
    // ============================================================

    // 댓글 번호로 삭제할 댓글 한 건을 조회함
    @Transactional
    public void delete(Long commentId, Long userId) {

        Comment comment = commentRepository.findById(commentId)
                    .orElseThrow(
                        ()-> new ApiException(
                            HttpStatus.NOT_FOUND,
                            "COMMENT_NOT_FOUND",
                            "댓글을 찾을수 없음"
                        )
                );

        // 삭제할 때도 댓글 작성자와 로그인한 회원의 번호가 같은지 확인함
        if(!comment.getUser().getId().equals(userId)) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "NOT_OWNER",
                    "작성자만 삭제 가능"
            );
        }

        // 댓글 한 건만 삭제함. 댓글이 달린 원글은 그대로 유지됨
        commentRepository.delete(comment);
    }
}
