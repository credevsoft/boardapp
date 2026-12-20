// ============================================================
// 현재 로그인한 회원 조회
// ============================================================

// 공통 api 함수를 통해 서버에 로그인 상태를 요청함
import { api } from './api.js';

// AuthController의 /me 응답에 들어 있는 authenticated 값으로 로그인 여부를 구분함
// true  | 회원 정보가 담긴 user 객체 반환
// false | 로그인한 회원이 없으므로 null 반환
export async function currentUser() {
    const result = await api('/api/auth/me');
    return result.authenticated ? result.user : null;
}

// ============================================================
// 로그아웃 처리
// ============================================================

// POST /api/auth/logout 요청을 받은 서버가 현재 로그인 세션을 무효화함
// 응답이 성공하면 로그인 화면으로 이동하고 실패하면 호출한 쪽에서 오류를 처리함
export async function logout() {
    await api('/api/auth/logout', { method: 'POST' });
    location.href = '/login.html';
}
