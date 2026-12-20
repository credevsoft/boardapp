// ============================================================
// JSON 요청과 응답 처리
// ============================================================

/**
 * 회원가입, 로그인, 게시글, 댓글에서 공통으로 사용하는 API 호출 함수
 * 같은 출처로 요청할 때 브라우저가 JSESSIONID 쿠키를 전송함
 * 이 실습에는 CSRF 방어가 포함되지 않음
 * @param {string} path 요청 경로 (예: /api/posts)
 * @param {object} options 요청 메서드, 헤더, 본문 등
 * @returns {Promise<any>} JSON 응답 또는 본문이 없을 때 null
 */
export async function api(path, options = {}) {

    // HTTP 메서드를 생략하면 GET으로 조회함
    // Accept는 서버에서 받을 응답 형식으로 JSON을 지정함
    const method = (options.method || 'GET').toUpperCase();
    const headers = { Accept: 'application/json', ...options.headers };

    // 본문이 있을 때만 Content-Type을 추가해 전송할 데이터의 형식을 알림
    // 예를 들어 게시글 조회는 본문 없이, 등록은 제목과 내용을 JSON 본문에 담아 요청함
    if (options.body !== undefined) {
        headers['Content-Type'] = 'application/json';
    }

    // ============================================================
    // 같은 출처로 요청 전송
    // ============================================================

    // /api로 시작하는 경로는 현재 페이지와 같은 프로토콜, 호스트, 포트를 사용함
    // 예를 들어 127.0.0.1:8088에서 /api/posts를 요청하면 Nginx를 거쳐 앱에 전달됨
    //
    // credentials의 same-origin은 같은 출처 요청에 쿠키를 포함하는 설정
    // JSON.stringify로 요청 본문의 객체를 JSON 문자열로 변환함
    let response;
    try {
        response = await fetch(path, {
            ...options,
            method,
            credentials: 'same-origin',
            headers,
            body: options.body === undefined ? undefined : JSON.stringify(options.body),
        });
    } catch {
        throw new Error('서버에 연결할 수 없습니다.');
    }

    // ============================================================
    // 상태 코드와 오류 메시지 처리
    // ============================================================

    // 댓글 삭제나 로그아웃이 성공하면 서버에서 204 No Content를 반환함
    // 읽을 본문이 없으므로 JSON 변환을 생략하고 null 반환
    if (response.status === 204) {
        return null;
    }

    // fetch는 400이나 500 응답도 반환하므로 response.ok로 성공 여부를 확인함
    // 응답 본문을 JSON으로 읽지 못하면 payload에 null을 대입함
    const payload = await response.json().catch(() => null);
    if (response.ok) {
        return payload;
    }

    // 필드별 검증 오류가 여러 개면 문자열만 추려 Set으로 중복을 제거함
    // 필드별 오류가 없으면 서버 메시지, HTTP 상태 코드 순으로 표시할 내용을 결정함
    const details = Object.values(payload?.fieldErrors || {})
        .filter(value => typeof value === 'string');
    throw new Error(details.length
        ? [...new Set(details)].join(' ')
        : payload?.message || `요청 실패 (HTTP ${response.status}).`);
}

// ============================================================
// 공통 안내 문구 표시
// ============================================================

// notice의 두 번째 인수가 true이면 ok 클래스를 추가해 성공 색상을 적용함
// 기본값 false일 때는 ok 클래스를 제거해 오류 색상을 사용함
export function notice(message, ok = false) {
    const el = document.querySelector('#notice');
    if (el) {
        el.textContent = message;
        el.classList.toggle('ok', ok);
    }
}

// ============================================================
// 작성일과 수정일 표시 형식
// ============================================================

// 예를 들어 2026-10-01T09:30:15를 2026-10-01 09:30으로 표시함
// 시간대 변환 없이 분까지만 표시하고 날짜가 없으면 하이픈을 사용함
export function formatDate(raw) {
    if (!raw) {
        return '-';
    }
    return String(raw).replace('T', ' ').slice(0, 16);
}
