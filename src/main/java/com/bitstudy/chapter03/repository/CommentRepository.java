package com.bitstudy.chapter03.repository;

import com.bitstudy.chapter03.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;


// ============================================================
// 게시글 번호를 이용한 댓글 조회와 삭제
// ============================================================

// Comment의 기본 키는 댓글 번호인 id임
// 아래 메서드 이름에 사용한 PostId는 댓글이 참조하는 게시글의 번호인 post.id를 의미함
public interface CommentRepository
        extends JpaRepository<Comment, Long> {

    // 작성 시각을 기준으로 내림차순 정렬함
    // 작성 시각이 같으면 댓글 번호가 큰 댓글부터 조회함
    List<Comment> findByPostIdOrderByCreatedAtDescIdDesc(Long postId);

    // PostService에서 원글을 삭제하기 전에 해당 글의 댓글을 모두 삭제할 때 사용함
    // 댓글 한 건을 삭제할 때는 JpaRepository의 delete를 사용함
    void deleteByPostId(Long postId);

}
