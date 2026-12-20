package com.bitstudy.chapter03.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;


// ============================================================
// 게시판 회원과 users 테이블
// ============================================================

// 게시판에 회원가입하면 User 객체 한 개를 users 테이블의 한 행으로 저장함
// DB에 접속하는 MySQL 계정 boardapp과 게시판에 가입하는 회원은 별도로 관리함
@Entity
@Table(
        name="users"

)
public class User {

    // 회원 번호를 기본 키로 사용함. 새 회원을 저장할 때 MySQL이 번호를 부여함
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 이름은 필수 항목이며 최대 50자로 제한함. 같은 이름으로 여러 회원이 가입할 수 있음
    @Column(nullable = false, length = 50)
    private String name;

    // 로그인할 때 이메일로 회원을 구분하므로 unique = true로 중복을 방지하는 제약을 설정함
    @Column(nullable = false, length = 200, unique = true)
    private String email;

    // UserService에서 BCrypt로 생성한 비밀번호 해시값을 저장함
    @Column(nullable = false, length = 100)
    private String passwordHash;

    // 가입일은 JPA가 생성하는 UPDATE 문에서 제외함
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;


    // ============================================================
    // 회원 객체 생성과 가입일 기록
    // ============================================================

    // JPA가 DB에서 조회한 값으로 객체를 만들 때 사용하는 기본 생성자
    protected User() { }

    // 회원가입 시 UserService가 이름, 이메일, 비밀번호 해시값을 전달함
    // 회원 번호와 가입일은 저장 과정에서 자동으로 결정됨
    public User(String name, String email, String passwordHash) {
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    // JPA가 새 회원을 저장하기 직전에 호출함. 애플리케이션의 현재 시각을 가입일로 기록함
    @PrePersist

    void created() {
        createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
}
