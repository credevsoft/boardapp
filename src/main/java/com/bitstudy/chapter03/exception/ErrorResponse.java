package com.bitstudy.chapter03.exception;

import java.util.Map;


// ============================================================
// 오류 응답의 공통 형식
// ============================================================

// API 요청이 실패하면 오류 코드, 안내 메시지, 항목별 오류를 하나의 JSON 객체로 반환함
public record ErrorResponse(

        // 프로그램에서 오류의 종류를 구분하는 값. 예를 들어 입력값 오류는 VALIDATION_ERROR로 표시함
        String code,

        // 사용자에게 보여 줄 오류 설명
        String message,

        // 입력 항목 이름을 키로, 해당 항목의 오류 메시지를 값으로 저장함
        Map<String, String> fieldErrors
) {

    // 특정 입력 항목과 관련 없는 오류는 코드와 메시지만 전달함
    // Map.of()로 빈 맵을 생성하므로 JSON에서 fieldErrors는 빈 객체 {}로 표시됨
    public ErrorResponse(String code, String message) {
        this(code, message, Map.of());
    }
}
