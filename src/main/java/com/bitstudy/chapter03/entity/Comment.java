package com.bitstudy.chapter03.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;


// ============================================================
// 댓글과 게시글, 회원의 관계
// ============================================================

// Comment 객체 한 개가 comments 테이블의 한 행에 해당함
// ------------------------------------------------------------
// 컬럼    | 역할      | 연결 대상
// ------------------------------------------------------------
// id      | 기본 키   | 댓글 자체의 번호
// post_id | 외래 키   | 댓글이 달린 게시글의 posts.id
// user_id | 외래 키   | 댓글 작성자의 users.id
@Entity
@Table(name = "comments")
public class Comment {

    // 댓글을 저장할 때 MySQL이 부여하는 기본 키. 수정하거나 삭제할 댓글 한 건을 찾는 데 사용함
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    // 댓글 본문을 필수 항목으로 설정하고 CommentRequest와 동일하게 최대 1,000자로 제한함
    @Column(nullable = false, length = 1000)
    String content;

    // 여러 댓글이 같은 게시글을 참조할 수 있으므로 다대일 관계로 설정함
    // post_id 컬럼에 댓글이 달린 글의 번호를 저장함
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name="post_id", nullable = false)
    Post post;

    // comments.user_id는 댓글 작성자의 회원 번호
    // 게시글을 작성한 회원과 댓글을 작성한 회원은 서로 다를 수 있음
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    User user;

    // JPA가 댓글을 수정할 때 작성일 컬럼을 UPDATE 문에서 제외함
    @Column(nullable = false, updatable = false)
    LocalDateTime createdAt;

    @Column(nullable = false)
    LocalDateTime updatedAt;


    // ============================================================
    // 댓글 등록과 수정
    // ============================================================

    // JPA가 조회한 댓글을 객체로 만들 때 사용하는 기본 생성자
    protected Comment() {}

    // 댓글을 등록할 때 CommentService에서 댓글 내용, 게시글, 작성자 객체를 함께 전달함
    public Comment(String content, Post post, User user) {
        this.content = content;
        this.post = post;
        this.user = user;
    }

    // 새 댓글을 저장하기 직전에 작성일과 수정일에 같은 시각을 기록함
    @PrePersist
    void created() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    // JPA가 변경된 댓글을 DB에 반영하기 직전에 수정일을 갱신함
    @PreUpdate
    void updated() {
        updatedAt = LocalDateTime.now();
    }

    // 댓글 수정 시 내용만 변경함. 댓글이 달린 게시글과 작성자는 그대로 유지함
    public void edit(String content) {
        this.content = content;
    }

    public Long getId() { return id; }
    public String getContent() { return content; }
    public Post getPost() { return post; }
    public User getUser() { return user; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
