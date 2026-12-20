package com.bitstudy.chapter03.controller;

import com.bitstudy.chapter03.dto.SignupRequest;
import com.bitstudy.chapter03.dto.UserResponse;
import com.bitstudy.chapter03.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


// ============================================================
// 회원가입 요청 처리
// ============================================================

// 회원가입 화면에서 전송한 POST /api/users 요청을 처리함
@RestController
@RequestMapping("/api/users")
public class UserController {

    // 회원가입에 사용할 UserService를 생성자로 전달받음
    private final UserService userService;
    public UserController(UserService userService) {
        this.userService = userService;
    }

    // @RequestBody로 요청 본문의 JSON을 SignupRequest로 변환함
    // @Valid로 이름, 이메일, 비밀번호의 입력 조건을 검사함
    @PostMapping
    public ResponseEntity<UserResponse> signup(
            @Valid @RequestBody SignupRequest request
            ) {

        // 회원가입에 성공하면 HTTP 201과 함께 새 회원의 정보를 UserResponse로 반환함
        return ResponseEntity
                .status(201)
                .body(userService.signup(request));
    }
}
