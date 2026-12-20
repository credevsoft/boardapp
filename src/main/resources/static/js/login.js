// ============================================================
// 로그인 입력란과 이메일 저장 설정
// ============================================================

// 아이디 저장은 이메일만 기억하는 기능으로 자동 로그인과는 다름
//
// chapter03SavedEmail | 로그인 화면에 미리 채울 이메일을 저장하는 쿠키
// JSESSIONID          | 서버가 로그인 세션을 찾을 때 사용하는 쿠키
import { api, notice } from './common/api.js';

const form = document.querySelector('#login-form');
const emailInput = form.querySelector('input[name="email"]');
const rememberId = document.querySelector('#remember-id');
const cookieName = 'chapter03SavedEmail';

// ============================================================
// 저장된 이메일 조회
// ============================================================

// document.cookie에서 읽을 수 있는 쿠키를 세미콜론과 공백으로 분리함
// 쿠키 이름 뒤에 등호까지 붙여 같은 접두어를 쓰는 다른 쿠키와 구별함
const savedEmailCookie = document.cookie
    .split('; ')
    .find(row => row.startsWith(`${cookieName}=`));

// 이름과 등호를 제외한 값만 잘라 내고 decodeURIComponent로 이메일을 복원함
// 예를 들어 %40은 @로 복원됨. 값이 손상된 경우에는 자동 입력을 생략함
if (savedEmailCookie) {
    const encodedEmail = savedEmailCookie.slice(cookieName.length + 1);

    try {
        emailInput.value = decodeURIComponent(encodedEmail);
        rememberId.checked = true;
    } catch {
    }
}

// ============================================================
// 로그인 요청
// ============================================================

// preventDefault로 브라우저의 기본 폼 전송을 막고 API로 요청을 보냄
form.addEventListener('submit', async (e) => {
    e.preventDefault();

    // FormData로 name이 있는 입력 항목을 읽어 email과 password를 가진 객체로 변환함
    // 아이디 저장 체크박스에는 name이 없으므로 로그인 요청에 포함되지 않음
    const data = Object.fromEntries(new FormData(e.currentTarget));

    try {
        await api('/api/auth/login', {
            method: 'POST',
            body: data
        });

        // ============================================================
        // 로그인 성공 후 이메일 저장 또는 삭제
        // ============================================================

        // 로그인 요청이 성공한 경우에만 저장 여부를 반영함
        // HTTPS로 접속했을 때 Secure를 추가해 HTTPS에서만 해당 쿠키를 보내도록 설정함
        const secure = location.protocol === 'https:' ? '; Secure' : '';

        // Max-Age는 쿠키를 보관할 시간이며 단위는 초
        // 선택한 경우 | 이메일을 인코딩해 2,592,000초(30일) 동안 저장
        // 해제한 경우 | 같은 이름과 경로로 Max-Age=0을 지정해 기존 쿠키 삭제
        if (rememberId.checked) {
            document.cookie =
                `${cookieName}=${encodeURIComponent(data.email)}; Max-Age=2592000; Path=/; SameSite=Lax${secure}`;
        } else {
            document.cookie =
                `${cookieName}=; Max-Age=0; Path=/; SameSite=Lax${secure}`;
        }

        // 로그인이 완료되면 게시판 목록으로 이동함
        // 요청이 실패하면 화면을 유지하고 안내 영역에 오류를 표시함
        location.href = '/posts.html';

    } catch (err) {
        notice(err.message);
    }
});
