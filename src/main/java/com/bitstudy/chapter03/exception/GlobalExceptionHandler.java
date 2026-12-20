package com.bitstudy.chapter03.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.LinkedHashMap;
import java.util.Map;


// ============================================================
// 컨트롤러 예외의 공통 처리
// ============================================================

// @RestControllerAdvice로 여러 컨트롤러에서 발생하는 예외를 한 곳에서 처리함
// 각 예외의 종류에 따라 HTTP 상태와 응답 본문을 결정함
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 서비스에서 던진 ApiException의 상태, 코드, 메시지를 그대로 사용함
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorResponse> api(ApiException ex) {
        return ResponseEntity
                .status(ex.getStatus())
                .body(new ErrorResponse(ex.getCode(), ex.getMessage()));
    }


    // ============================================================
    // 입력값 검사 실패
    // ============================================================

    // @Valid의 검사 조건을 만족하지 못한 항목을 모아 HTTP 400으로 반환함
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> validation(MethodArgumentNotValidException ex) {

        // 오류 항목을 넣은 순서대로 유지하기 위해 LinkedHashMap을 사용함
        Map<String, String> fields = new LinkedHashMap<>();

        // 한 항목에 여러 오류가 있을 때 putIfAbsent로 처음 저장한 메시지를 유지함
        // 예를 들어 같은 제목에 길이 오류와 빈 값 오류가 함께 있어도 메시지는 하나만 저장함
        for(FieldError e: ex.getBindingResult().getFieldErrors()) {
            fields.putIfAbsent(e.getField(), e.getDefaultMessage());
        }

        // 공통 오류 코드와 안내 문구에 항목별 오류 메시지를 함께 담아 반환함
        return  ResponseEntity
                .badRequest()
                .body(
                        new ErrorResponse(
                            "VALIDATION_ERROR", "입력값을 확인해 주세요.", fields
                        )
                );
    }


    // ============================================================
    // 요청 형식 오류
    // ============================================================

    // 요청 본문의 JSON을 읽을 수 없거나 숫자를 받아야 할 곳에 문자가 들어오면 HTTP 400으로 처리함
    // 예를 들어 /api/posts?page=abc는 page를 int로 변환할 수 없어 BAD_REQUEST가 반환됨
    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ErrorResponse> bad(Exception ex) {

        return ResponseEntity
                .badRequest()
                .body(
                        new ErrorResponse(
                                "BAD_REQUEST", "요청 형식이 올바르지 않음"
                        )
                );
    }


    // ============================================================
    // 그 밖의 예외 처리
    // ============================================================

    // 위의 처리 메서드에 해당하지 않는 예외는 HTTP 500으로 반환함
    // 브라우저에는 예외의 내부 정보 대신 공통 안내 문구를 전달함
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> unknown(Exception ex) {

        return ResponseEntity
                .status(500)
                .body(
                        new ErrorResponse(
                                "SERVER_ERROR", "서버 오류가 발생했습니다"
                        )
                );
    }
}
