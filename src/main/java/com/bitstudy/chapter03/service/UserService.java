package com.bitstudy.chapter03.service;

import com.bitstudy.chapter03.dto.SignupRequest;
import com.bitstudy.chapter03.dto.UserResponse;
import com.bitstudy.chapter03.entity.User;
import com.bitstudy.chapter03.exception.ApiException;
import com.bitstudy.chapter03.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;


// ============================================================
// 회원가입과 로그인 처리
// ============================================================

// 컨트롤러에서 전달받은 입력값에 회원가입과 로그인 규칙을 적용함
// 회원 정보는 UserRepository로 조회하고 저장함
@Service
public class UserService {

    // 회원 저장, 이메일 중복 확인, 이메일과 회원 번호를 이용한 조회에 사용
    private final UserRepository userRepository;
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // 회원가입 시 encode로 비밀번호 해시를 생성함
    // 로그인 시 matches로 입력한 값이 저장된 해시와 일치하는지 확인함
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();


    // ============================================================
    // 회원가입
    // ============================================================

    // 가입 조건 검사와 새 회원 저장을 하나의 트랜잭션에서 처리함
    @Transactional
    public UserResponse signup(SignupRequest request) {

        // 이름과 이메일 앞뒤의 공백을 제거함
        // 회원가입과 로그인 시 이메일을 같은 기준으로 비교하기 위해 소문자로 변환함
        String name = request.name().trim();

        String email = request.email().trim().toLowerCase(Locale.ROOT);

        // 이름이 비어 있으면 가입을 중단하고 HTTP 400으로 처리함
        if(name.isBlank()) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "이름을 입력하시오"
            );
        }

        // 가입한 회원이 있는 이메일이면 existsByEmail이 true를 반환함
        // 기존 회원의 이메일과 중복되면 HTTP 409로 처리함
        if(userRepository.existsByEmail(email)) {
            throw new ApiException(
                    HttpStatus.CONFLICT, "DUPLCATE_EMAIL", "이미 사용중인 이메일 입니다."
            );
        }

        // 이름, 이메일, 비밀번호 해시를 새 User 객체에 담아 저장함
        // 비밀번호는 앞뒤 공백도 포함한 입력 원문을 encode에 전달함
        User savedUser = userRepository.save(
                new User(
                        name, email, encoder.encode(request.password())
                )
        );

        // 저장한 회원의 번호, 이름, 이메일만 UserResponse에 담아 반환함
        return UserResponse.from(savedUser);
    }


    // ============================================================
    // 로그인 정보 확인
    // ============================================================

    // readOnly = true로 조회용 트랜잭션임을 지정함
    @Transactional(readOnly = true)
    public User login(String email, String password) {

        // 회원가입 때와 같은 방식으로 이메일을 정리한 뒤 회원을 조회함
        // 조회 결과가 비어 있으면 orElse(null)에 의해 user에 null이 들어감
        User user = userRepository.findByEmail(email.trim().toLowerCase(Locale.ROOT))
                                .orElse(null);

        // 논리합 연산자 ||는 앞의 조건이 참이면 뒤의 조건을 검사하지 않음
        // 회원이 존재하는 경우에만 matches로 비밀번호를 확인함
        // 회원이 없거나 비밀번호가 일치하지 않으면 HTTP 401로 처리함
        if(user == null || !encoder.matches(password, user.getPasswordHash())) {
            throw new ApiException(
                    HttpStatus.UNAUTHORIZED,
                    "LOGIN_FAILED",
                    "일치하는 회원 정보가 없습니다."
            );
        }

        // 확인된 회원을 반환하면 AuthController가 회원 번호를 세션에 저장함
        return user;
    }


    // ============================================================
    // 회원 번호로 로그인한 회원 조회
    // ============================================================

    // GET /api/auth/me 요청에서 세션에 보관한 번호로 회원을 찾을 때 사용함
    // 해당 번호의 회원이 더 이상 존재하지 않으면 HTTP 401로 처리함
    @Transactional(readOnly = true)
    public User require(Long id) {

        return userRepository.findById(id)
                .orElseThrow(
                        ()-> new ApiException(
                                HttpStatus.UNAUTHORIZED,
                                "AUTH_REQUIRED",
                                "로그인이 필요합니다."
                        )
                );
    }
}
