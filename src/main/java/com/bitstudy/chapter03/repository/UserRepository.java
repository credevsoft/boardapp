package com.bitstudy.chapter03.repository;

import com.bitstudy.chapter03.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;


// ============================================================
// 회원 조회와 이메일 중복 확인
// ============================================================

// JpaRepository<User, Long>에서 User는 관리할 엔티티, Long은 기본 키인 회원 번호의 타입
// 회원 저장에 사용하는 save와 회원 번호로 조회하는 findById는 상속받아 사용함
public interface UserRepository
        extends JpaRepository<User, Long> {

    // 회원가입할 때 해당 이메일로 가입한 회원이 이미 있으면 true를 반환함
    boolean existsByEmail(String email);

    // 로그인할 때 이메일로 회원 한 명을 조회함
    // 조회한 회원이 없을 수 있으므로 Optional로 반환하고 빈 값 처리는 UserService에서 담당함
    Optional<User> findByEmail(String email);
}
