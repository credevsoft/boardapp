package com.bitstudy.chapter03.dto;

import jakarta.validation.constraints.NotBlank;


// ============================================================
// 로그인 요청에 사용하는 이메일과 비밀번호
// ============================================================

// AuthController에서 email()과 password()로 입력값을 읽음
// 이메일로 회원을 찾고 비밀번호를 확인하는 작업은 UserService에서 처리함
public record LoginRequest(

        // @NotBlank는 null, 빈 문자열, 공백으로만 구성된 문자열을 허용하지 않음
        @NotBlank(message = "이메일 입력하시오") String email,
        @NotBlank(message = "비번 입력하시오") String password
) {
}
