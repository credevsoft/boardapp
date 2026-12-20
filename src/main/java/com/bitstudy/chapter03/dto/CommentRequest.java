package com.bitstudy.chapter03.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;


// ============================================================
// 댓글 등록과 수정에 사용하는 요청
// ============================================================

// 요청 본문에는 댓글 내용만 전달함
// 등록할 때는 URL의 postId로 게시글을 찾고 수정할 때는 commentId로 댓글을 찾음
public record CommentRequest(

        // 공백으로만 구성된 댓글은 등록하거나 수정할 수 없음
        // 댓글 내용은 최대 1,000자로 제한함
        @NotBlank(message = "댓글 내용 입력하시오")
        @Size(max = 1000, message = "댓글은 최대 1000글자 까지만 가능")
        String content
) {

}
