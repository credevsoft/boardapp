package com.bitstudy.chapter03.dto;

import com.bitstudy.chapter03.entity.User;


// ============================================================
// 브라우저에 전달할 회원 정보
// ============================================================

// 회원가입, 로그인, 내 정보 조회에 공통으로 사용하는 응답
// 회원 번호, 이름, 이메일만 포함하고 비밀번호 해시값은 제외함
public record UserResponse(
    Long id,
    String name,
    String email
) {

    // User 엔티티에서 응답에 필요한 값만 꺼내 새 UserResponse를 생성함
    public static UserResponse from(User u) {
        return new UserResponse(
            u.getId(),
            u.getName(),
            u.getEmail()
        );
    }
}
