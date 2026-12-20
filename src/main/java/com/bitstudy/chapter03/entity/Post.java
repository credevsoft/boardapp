package com.bitstudy.chapter03.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;


// ============================================================
// 게시글과 작성자의 관계
// ============================================================

// Post 객체 한 개가 posts 테이블의 한 행에 해당함
// 제목과 본문은 posts 테이블에 저장하고 작성자는 user_id로 연결함
@Entity
@Table(name = "posts")
public class Post {

    // 게시글 번호를 기본 키로 사용함. 새 글을 저장할 때 MySQL이 번호를 부여함
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 제목은 필수 항목이며 컬럼 길이는 PostRequest의 최대 길이와 같은 100으로 설정함
    @Column(nullable = false, length = 100)
    private String title;

    // 게시글 본문을 저장할 컬럼은 MySQL의 TEXT 타입으로 설정함
    // 본문의 입력 길이는 PostRequest에서 검사함
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    // 한 회원이 글 3개를 작성하면 posts 테이블의 3개 행에 같은 user_id가 저장됨
    // 여러 글이 한 회원을 참조하므로 @ManyToOne으로 다대일 관계를 설정함
    // LAZY는 작성자 이름과 같은 회원 정보가 필요할 때까지 조회를 미룰 수 있게 함
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // 작성일은 최초 저장 시에만 기록하고 JPA가 생성하는 UPDATE 문에서는 제외함
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // 수정일은 처음 저장할 때도 값이 필요하므로 아래의 created()에서 작성일과 같은 값으로 설정함
    @Column(nullable = false)
    private LocalDateTime updatedAt;


    // ============================================================
    // 게시글 생성과 수정
    // ============================================================

    // JPA가 DB에서 읽어 온 값으로 객체를 만들 때 사용하는 기본 생성자
    protected Post() {}

    // 새 글을 등록할 때 PostService가 제목, 본문, 로그인한 회원 객체를 전달함
    public Post(String title, String content, User user) {
        this.title = title;
        this.content = content;
        this.user = user;
    }

    // JPA가 새 글을 저장하기 직전에 호출함. 최초 작성일과 수정일을 같은 시각으로 설정함
    @PrePersist
    void created() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    // JPA가 변경된 글을 DB에 반영하기 직전에 수정일만 갱신함
    @PreUpdate
    void updated() {
        updatedAt = LocalDateTime.now();
    }

    // PostService에서 작성자를 확인한 뒤 제목과 본문을 변경함
    // JPA가 관리 중인 엔티티의 변경 사항은 flush 시점에 DB에 반영됨
    public void edit(String title, String content) {
        this.title = title;
        this.content = content;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public User getUser() { return user; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
