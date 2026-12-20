package com.bitstudy.chapter03.dto;

import com.bitstudy.chapter03.entity.Post;

import java.time.LocalDateTime;


// ============================================================
// 게시글 한 건의 상세 정보
// ============================================================

// 상세 조회, 등록, 수정 결과를 반환할 때 사용함
// 목록용 PostListResponse에 본문과 수정일이 추가된 구조
public record PostResponse(

        // 게시글 번호. 작성자의 회원 번호인 userId와 구분함
        Long id,

        // 상세 화면에 표시할 제목과 본문
        String title,
        String content,

        // userId는 본인이 작성한 글인지 비교하는 데 사용하고 userName은 작성자 이름을 표시할 때 사용함
        Long userId,
        String userName,

        // 작성일과 수정일이 다르면 상세 화면에 수정일도 표시함
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    // Post 객체에서 글 정보를 읽고 연결된 User 객체에서 작성자 번호와 이름을 가져옴
    public static PostResponse from(Post post) {
        return new PostResponse(
                post.getId(),
                post.getTitle(),
                post.getContent(),
                post.getUser().getId(),
                post.getUser().getName(),
                post.getCreatedAt(),
                post.getUpdatedAt()
        );
    }
}
