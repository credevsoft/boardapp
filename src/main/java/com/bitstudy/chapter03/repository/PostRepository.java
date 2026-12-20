package com.bitstudy.chapter03.repository;

import com.bitstudy.chapter03.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;


// ============================================================
// 검색 범위에 따른 게시글 조회
// ============================================================

// Spring Data JPA가 메서드 이름을 분석해 검색 조건을 구성함
// Pageable   | 요청할 페이지 번호, 페이지 크기, 정렬 기준
// Page<Post> | 현재 페이지의 게시글과 전체 게시글 수, 전체 페이지 수 등 조회 결과
public interface PostRepository
        extends JpaRepository<Post, Long> {

    // Title은 검색할 항목, Containing은 검색어 포함 여부, IgnoreCase는 대소문자 구분 없이 비교한다는 의미
    Page<Post> findByTitleContainingIgnoreCase(String keyword, Pageable pageable);

    // 본문에 검색어가 포함된 게시글 조회
    Page<Post> findByContentContainingIgnoreCase(String keyword, Pageable pageable);

    // Or 앞의 제목 조건과 뒤의 본문 조건에 검색어가 각각 필요함
    // PostService가 같은 검색어를 두 번 전달하므로 제목 또는 본문에 포함된 글이 조회됨
    Page<Post> findByTitleContainingIgnoreCaseOrContentContainingIgnoreCase(String titleKeyword, String contentKeyword, Pageable pageable);

}
