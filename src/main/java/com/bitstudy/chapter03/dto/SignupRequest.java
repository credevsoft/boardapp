package com.bitstudy.chapter03.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.nio.charset.StandardCharsets;


// ============================================================
// 회원가입 요청과 입력값 검사
// ============================================================

// 회원가입 화면에서 전송한 이름, 이메일, 비밀번호를 받는 record
// UserController의 @Valid가 아래 조건을 검사한 뒤 서비스에 값을 전달함
public record SignupRequest(

    // 이름은 공백만 입력할 수 없으며 최대 50자로 제한함
    @NotBlank(message = "이름 공백불가")
    @Size(max=50)
    String name,

    // @NotBlank로 빈 값을 확인하고 @Size로 길이, @Email로 이메일 형식을 검사함
    @NotBlank(message = "이메일 공백불가")
    @Size(max=200, message = "이메일은 200자 이하여야 합니다.")
    @Email
    String email,

    // 비밀번호가 없거나 공백으로만 이루어지면 입력 오류로 처리함
    @NotBlank(message = "비밀번호를 입력해 주세요.")
    String password
) {

    // ============================================================
    // 비밀번호의 길이와 UTF-8 바이트 수 검사
    // ============================================================

    // 문자열의 길이가 같아도 UTF-8로 변환한 바이트 수는 다를 수 있음
    // ------------------------------------------------------------
    // 입력 예시             | UTF-8 바이트 수 | 72바이트 제한
    // ------------------------------------------------------------
    // 영문 알파벳 25자      | 25바이트        | 통과
    // 완성형 한글 음절 25개 | 75바이트        | 초과
    @AssertTrue(message = "비밀번호는 앞뒤 공백 제외 8자 이상, 전체 UTF-8 기준 72바이트 이하여야 합니다.")
    public boolean isPasswordLengthValid() {

        // 빈 값은 @NotBlank에서 검사하므로 길이 오류를 추가하지 않음
        if (password == null || password.isBlank()) return true;

        // 최소 길이는 앞뒤 공백을 제거한 문자열로 검사함
        // BCrypt에는 공백을 포함한 원문을 전달하므로 72바이트 제한은 입력 전체에 적용함
        return password.trim().length() >= 8
                && password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }
}
