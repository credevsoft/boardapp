package com.bitstudy.chapter03.dto;

import com.bitstudy.chapter03.entity.Comment;

import java.time.LocalDateTime;


// ============================================================
// 댓글 한 건의 응답 데이터
// ============================================================

// 댓글 내용과 작성자 정보, 작성일과 수정일을 하나의 record에 담음
// 댓글 번호와 게시글 번호, 작성자 번호는 각각 다른 대상을 가리킴
public record CommentResponse(
        Long id,
        Long postId,
        Long userId,
        String userName,
        String content,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    // CommentService에서 조회한 댓글 엔티티를 응답 객체로 변환함
    public static CommentResponse from(Comment c) {
        return new CommentResponse(

                // 댓글 번호는 화면에서 해당 댓글을 수정하거나 삭제할 때 사용함
                c.getId() ,

                // 연결된 Post 객체에서 이 댓글이 달린 게시글 번호를 조회함
                c.getPost().getId() ,

                // 연결된 User 객체에서 댓글 작성자의 회원 번호와 이름을 차례로 조회함
                c.getUser().getId() ,
                c.getUser().getName(),

                // 댓글 본문, 작성일, 수정일을 record에 선언한 순서대로 전달함
                c.getContent() ,
                c.getCreatedAt() ,
                c.getUpdatedAt()
        );
    }

}
