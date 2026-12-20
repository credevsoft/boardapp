// ============================================================
// 상단 메뉴와 회원가입 링크 조회
// ============================================================

// HTML의 id로 회원 이름 표시 영역, 로그인 링크, 로그아웃 버튼을 찾음
import { currentUser, logout } from './auth.js';
const nameEl = document.querySelector('#nav-user'), loginLink = document.querySelector('#login-link'), logoutBtn = document.querySelector('#logout-btn');

// 홈 화면에는 상단 메뉴와 소개 영역에 회원가입 링크가 하나씩 있음
// querySelectorAll로 두 위치의 링크를 모두 조회함
const signupLinks = document.querySelectorAll('header nav a[href="/signup.html"], .hero a[href="/signup.html"]');

// ============================================================
// 로그인 상태에 따른 메뉴 표시
// ============================================================

// 로그인한 회원이 있으면 이름을 표시하고 로그인과 회원가입 링크를 숨김
// 로그아웃 버튼은 hidden 클래스를 제거해 표시함
// 회원 정보 조회가 실패하면 HTML의 기본 메뉴를 유지함
try {
    const user = await currentUser();
    if (user) {
        nameEl.textContent = `${user.name}님`;
        loginLink.classList.add('hidden');
        signupLinks.forEach(link => link.classList.add('hidden'));
        logoutBtn.classList.remove('hidden');
    }
}
catch {
}

// ============================================================
// 로그아웃 요청
// ============================================================

// auth.js의 logout 함수에서 서버 세션을 종료한 뒤 로그인 화면으로 이동함
// 요청이 실패하면 서버에서 받은 오류 메시지를 알림창에 표시함
logoutBtn.addEventListener('click', async () => {
    try {
        await logout();
    }
    catch (e) {
        alert(e.message);
    }
});
