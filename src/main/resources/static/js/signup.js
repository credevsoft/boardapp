// ============================================================
// 회원가입 입력값 조회
// ============================================================

// FormData가 입력란의 name과 값을 읽고 Object.fromEntries가 객체로 변환함
// 이름, 이메일, 비밀번호의 키를 서버의 SignupRequest 필드명과 일치시킴
import { api, notice } from './common/api.js';
document.querySelector('#signup-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const form = e.currentTarget;
    const data = Object.fromEntries(new FormData(form));

    // ============================================================
    // 비밀번호 최소 길이와 최대 바이트 수 검사
    // ============================================================

    // 최소 길이 | trim으로 앞뒤 공백을 제외하고 길이가 8 이상인지 검사
    // 최대 용량 | 공백을 포함한 원문을 UTF-8로 변환해 72바이트 이하인지 검사
    //
    // 완성형 한글 음절은 한 글자가 3바이트이므로 24자는 72바이트, 25자는 75바이트임
    // trim은 길이를 검사할 때만 사용하고 서버에 보낼 비밀번호는 그대로 유지함
    if (data.password.trim().length < 8 || new TextEncoder().encode(data.password).length > 72) {
        notice('비밀번호는 앞뒤 공백을 제외하고 8~72자, 공백 포함 UTF-8 기준 최대 72바이트입니다.');
        return;
    }

    // ============================================================
    // 회원 등록 요청
    // ============================================================

    // POST /api/users로 회원 정보를 전송함
    // 가입에 성공하면 홈으로 이동하고 로그인은 별도로 진행함
    // 가입에 실패하면 입력값은 유지하고 오류 문구를 표시함
    try {
        await api('/api/users', { method: 'POST', body: data });
        location.href = '/index.html';
    }
    catch (err) {
        notice(err.message);
    }
});
