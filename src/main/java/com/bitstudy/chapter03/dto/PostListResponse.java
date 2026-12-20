package com.bitstudy.chapter03.dto;

import com.bitstudy.chapter03.entity.Post;

import java.time.LocalDateTime;


// ============================================================
// 게시판 목록의 한 행
// ============================================================

// 게시글 한 건을 화면의 한 행에 표시할 데이터로 구성함
// PostPageResponse의 content에는 현재 페이지에 해당하는 행들을 담음
public record PostListResponse(

        // 게시글 번호는 제목을 클릭했을 때 어떤 글의 상세 화면을 열지 결정하는 데 사용함
        Long id,
        String title,
        Long userId,
        String userName,
        LocalDateTime createdAt
) {

    // 작성자 이름은 게시글에 연결된 User 객체에서 조회함
    // 지연 로딩된 회원 정보를 읽을 수 있도록 PostService의 트랜잭션 안에서 변환함
    public static PostListResponse from(Post post) {
        return new PostListResponse(
                post.getId(),
                post.getTitle(),
                post.getUser().getId(),
                post.getUser().getName(),
                post.getCreatedAt()
        );
    }
}
