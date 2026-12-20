// ============================================================
// 게시글 작성과 수정 화면 구분
// ============================================================

// 하나의 폼을 사용하고 주소의 id 값으로 등록과 수정을 구분함
//
// /post-form.html      | 새 게시글 작성
// /post-form.html?id=7 | 7번 게시글 수정
import { api, notice } from './common/api.js';
import { currentUser } from './common/auth.js';
const query = new URLSearchParams(location.search);
const id = query.get('id'), form = document.querySelector('#post-form');
const submit = document.querySelector('#submit-btn');

// 검색어, 검색 범위, 정렬과 페이지 정보를 골라 목록 링크에 전달함
// 수정 중 목록으로 돌아갈 때도 기존 검색 조건을 유지함
const filters = new URLSearchParams();
for (const key of ['page', 'size', 'keyword', 'searchType', 'sort']) {
    if (query.has(key)) filters.set(key, query.get(key));
}
if (filters.size) document.querySelector('.heading a[href="/posts.html"]').href = `/posts.html?${filters}`;

// ============================================================
// 수정할 게시글과 작성자 확인
// ============================================================

// 글 번호가 있으면 화면 제목과 제출 버튼을 수정용으로 바꿈
// 기존 게시글을 조회하는 동안 저장되지 않도록 제출 버튼을 비활성화함
if (id) {
    document.querySelector('#form-title').textContent = '게시글 수정';
    submit.textContent = '수정';
    submit.disabled = true;
    try {

        // Promise.all로 게시글과 로그인한 회원 정보를 함께 요청함
        // 두 응답이 모두 도착하면 글의 userId와 회원의 id를 비교함
        const [p, user] = await Promise.all([api(`/api/posts/${encodeURIComponent(id)}`), currentUser()]);
        if (!user || p.userId !== user.id)
            throw new Error('작성자만 수정할 수 있습니다.');

        // 본인이 작성한 글이면 기존 제목과 내용을 입력란에 채우고 수정 버튼을 활성화함
        // 조회에 실패하거나 작성자가 다르면 오류 문구를 표시하고 버튼은 비활성 상태로 유지함
        form.elements.title.value = p.title;
        form.elements.content.value = p.content;
        submit.disabled = false;
    }
    catch (err) {
        notice(err.message);
    }
}

// ============================================================
// 게시글 등록과 수정 요청
// ============================================================

// 등록 버튼과 Enter 키로 발생하는 폼 제출을 submit 이벤트에서 함께 처리함
form.addEventListener('submit', async (e) => {
    e.preventDefault();

    // 응답을 기다리는 동안 같은 글이 중복 등록되지 않도록 제출 버튼을 비활성화함
    // 이미 처리 중인 폼이면 추가 요청 없이 함수를 종료함
    if (submit.disabled) return;
    submit.disabled = true;
    const body = { title: form.elements.title.value, content: form.elements.content.value };
    try {

        // 새 글 등록 | POST /api/posts
        // 기존 글 수정 | PUT /api/posts/글번호
        // 두 요청 모두 제목과 내용을 JSON 본문으로 전송함
        const result = await api(id ? `/api/posts/${encodeURIComponent(id)}` : '/api/posts', { method: id ? 'PUT' : 'POST', body });

        // 서버에서 반환한 글 번호로 상세 화면을 열고 기존 목록의 검색 조건을 이어서 전달함
        location.href = `/post-detail.html?id=${encodeURIComponent(result.id)}` + (filters.size ? `&${filters}` : '');
    }
    catch (err) {

        // 저장에 실패하면 입력 내용을 유지하고 다시 제출할 수 있도록 버튼을 활성화함
        submit.disabled = false;
        notice(err.message);
    }
});
