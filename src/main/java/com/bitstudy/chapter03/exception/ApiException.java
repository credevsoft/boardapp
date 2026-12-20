package com.bitstudy.chapter03.exception;

import org.springframework.http.HttpStatus;


// ============================================================
// 서비스에서 발생한 오류 정보 전달
// ============================================================

// 서비스가 HTTP 상태, 오류 코드, 메시지를 예외에 담아 던지면
// GlobalExceptionHandler가 이 정보를 사용해 HTTP 응답을 생성함
public class ApiException extends RuntimeException  {
    private final HttpStatus status;
    private final String code;

    // 예외가 발생한 원인을 전달하는 세 가지 값을 생성자에서 초기화함
    public ApiException(HttpStatus status, String code, String message) {

        // 상위 클래스인 RuntimeException에 메시지를 전달하면 getMessage()로 조회할 수 있음
        super(message);

        // HTTP 응답에 사용할 상태. 예를 들어 게시글이 없으면 NOT_FOUND에 해당하는 404를 사용함
        this.status = status;

        // 호출한 쪽에서 오류를 구분할 코드. 예를 들어 글이 없으면 POST_NOT_FOUND를 사용함
        this.code = code;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getCode() {
        return code;
    }
}
