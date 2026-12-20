package com.bitstudy.chapter03.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;


// ============================================================
// 게시글 등록과 수정에 사용하는 요청
// ============================================================

// 새 글을 등록할 때와 기존 글을 수정할 때 모두 제목과 본문을 입력받음
// 수정할 글 번호는 URL에서, 작성자 정보는 로그인 세션에서 확인함
public record PostRequest(

        // 제목은 필수 입력 항목이며 입력한 문자열의 길이는 2자 이상 100자 이하로 제한함
        @NotBlank(message = "제목은 빈칸 금지")
        @Size(min=2, max=100, message = "제목은 2~100글자 사이로만 가능")
        String title,

        // 본문은 공백만 입력할 수 없으며 글쓰기 화면과 서버 모두 최대 5,000자로 제한함
        @NotBlank(message = "내용은 빈칸 금지")
        @Size(max = 5000, message = "본문은 5000자까지 입력할 수 있습니다.")
        String content
) {

    // 제목 앞뒤의 공백을 제거한 길이를 추가로 검사함
    // 예를 들어 "글 "은 공백을 포함하면 2자이지만 trim()을 적용하면 1자이므로 검사에 실패함
    // null은 위의 @NotBlank에서 처리함. trim()은 길이 검사용으로만 사용함
    @AssertTrue(message = "제목은 2~100글자 사이로만 가능")
    public boolean isTitleLengthValid() {
        return title == null || (2 <= title.trim().length() && title.trim().length() <= 100);
    }
}
