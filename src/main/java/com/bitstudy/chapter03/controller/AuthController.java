package com.bitstudy.chapter03.controller;

import com.bitstudy.chapter03.dto.UserResponse;
import com.bitstudy.chapter03.dto.LoginRequest;
import com.bitstudy.chapter03.entity.User;
import com.bitstudy.chapter03.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;


// ============================================================
// 로그인, 로그아웃, 현재 회원 조회
// ============================================================

// 공통 경로 /api/auth 뒤에 메서드별 경로를 붙여 요청 주소를 구성함
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    // 생성자를 통해 회원 조회와 로그인 정보 확인에 사용할 UserService를 전달받음
    private final UserService userService;
    public AuthController(UserService userService) {
        this.userService = userService;
    }


    // ============================================================
    // 로그인과 세션 생성
    // ============================================================

    // POST /api/auth/login 요청 본문의 JSON을 LoginRequest로 변환함
    // @Valid로 이메일과 비밀번호의 입력 조건을 검사함
    @PostMapping("/login")
    public UserResponse login(
            @Valid @RequestBody LoginRequest req,
            HttpServletRequest request) {

        // 이메일과 비밀번호가 일치해야 회원 객체를 반환받고 세션 처리로 넘어감
        User user = userService.login(req.email(), req.password());

        // getSession(true)는 기존 세션이 있으면 가져오고 없으면 새로 생성함
        HttpSession session = request.getSession(true);

        // 기존 세션에 저장한 값은 유지하면서 세션 ID를 새로 발급함
        request.changeSessionId();

        // 서버의 세션에 로그인한 회원 번호를 Long 타입으로 저장함
        // 다음 요청에서 필터와 컨트롤러가 LOGIN_USER_ID라는 이름으로 같은 값을 조회함
        session.setAttribute("LOGIN_USER_ID", user.getId());

        // 화면에 필요한 회원 번호, 이름, 이메일을 응답으로 반환
        return UserResponse.from(user);
    }


    // ============================================================
    // 로그아웃
    // ============================================================

    // POST /api/auth/logout 요청을 정상 처리하면 응답 본문 없이 HTTP 204를 보냄
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpServletRequest request) {

        // 로그아웃할 때는 기존 세션만 조회함
        HttpSession session = request.getSession(false);

        // 기존 세션이 있으면 무효화하여 로그인 정보도 함께 제거함
        if(session != null) {
            session.invalidate();
        }
    }


    // ============================================================
    // 현재 로그인 상태 조회
    // ============================================================

    // GET /api/auth/me 요청으로 메뉴에 표시할 로그인 상태와 회원 정보를 확인함
    @GetMapping("/me")
    public Map<String, Object> me(HttpServletRequest request) {

        // 기존 세션이 없으면 회원 번호를 null로 처리함
        HttpSession session = request.getSession(false);
        Long id = session == null ? null : (Long) session.getAttribute("LOGIN_USER_ID");

        // 로그인 상태에 따라 응답에 담을 값 결정
        // ------------------------------------------------------------
        // 구분          | authenticated | user
        // ------------------------------------------------------------
        // 로그인 전     | false         | null
        // 로그인 후     | true          | 회원 번호, 이름, 이메일
        Map<String, Object> result = new HashMap<>();
        result.put("authenticated", id != null);
        result.put("user", id == null ? null : UserResponse.from(userService.require(id)));

        return result;
    }
}
