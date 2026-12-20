// ============================================================
// 게시글 번호와 목록 주소 확인
// ============================================================

// 상세 화면의 주소에서 글 번호와 목록 검색 조건을 읽음
// 예를 들어 /post-detail.html?id=7&page=2는 3페이지에서 연 7번 글에 해당함
import { api, notice, formatDate } from './common/api.js';
import { currentUser } from './common/auth.js';
const query = new URLSearchParams(location.search);
const id = query.get('id');

// 목록으로 돌아갈 때 사용할 다섯 가지 조건만 복사함
// 글 번호인 id는 제외하고 목록 주소는 /posts.html로 지정함
const filters = new URLSearchParams();
for (const key of ['page', 'size', 'keyword', 'searchType', 'sort']) {
    if (query.has(key)) filters.set(key, query.get(key));
}
const listUrl = filters.size ? `/posts.html?${filters}` : '/posts.html';
document.querySelector('.heading a[href="/posts.html"]').href = listUrl;

// 글 제목, 댓글 작성 폼, 댓글 목록을 표시할 HTML 요소를 미리 조회함
// user에는 게시글과 댓글의 작성자를 비교할 때 사용할 현재 회원 정보를 저장함
const commentForm = document.querySelector('#comment-form');
const postTitle = document.querySelector('#post-title');
const container = document.querySelector('#comments');
let user = null;

// ============================================================
// 게시글 상세 조회
// ============================================================

// 주소에 글 번호가 없으면 제목 위치에 안내 문구를 표시하고 조회 요청을 생략함
async function load() {
    if (!id) {
        postTitle.textContent = '게시글 번호가 없습니다.';
        return;
    }
    try {

        // 현재 회원 정보를 확인하고 GET /api/posts/글번호로 게시글 한 건을 조회함
        // 게시글을 정상적으로 가져온 뒤에만 댓글 작성 폼을 표시함
        user = await currentUser();
        const p = await api(`/api/posts/${encodeURIComponent(id)}`);
        postTitle.textContent = p.title;
        commentForm.hidden = false;

        // 처음 등록할 때는 작성일과 수정일이 같으므로 작성일만 표시함
        // 두 시각이 다르면 작성자와 작성일 뒤에 수정일을 추가함
        const isEdited = p.updatedAt && p.createdAt !== p.updatedAt;

        let meta = `${p.userName} · 작성일: ${formatDate(p.createdAt)}`;

        if (isEdited) {
            meta += ` · 수정일: ${formatDate(p.updatedAt)}`;
        }

        // textContent로 작성 정보와 본문을 HTML 태그가 아닌 일반 텍스트로 표시함
        document.querySelector('#post-meta').textContent = meta;

        document.querySelector('#post-content').textContent = p.content;

        // ============================================================
        // 게시글 수정과 삭제 처리
        // ============================================================

        // 현재 회원 번호와 글의 작성자 번호가 같은 경우에만 버튼을 표시함
        // 실제 수정과 삭제 요청을 받은 서버에서도 작성자를 확인함
        const actions = document.querySelector('#post-actions');
        actions.replaceChildren();
        if (user && user.id === p.userId) {

            // 수정 화면으로 이동하는 링크에 글 번호와 검색 조건을 함께 전달함
            const edit = document.createElement('a');
            edit.className = 'button secondary';
            edit.href = `/post-form.html?id=${encodeURIComponent(id)}` + (filters.size ? `&${filters}` : '');
            edit.textContent = '수정';
            const del = document.createElement('button');
            del.className = 'button danger';
            del.textContent = '삭제';

            // 삭제를 취소하면 요청을 보내지 않고 종료함
            // 삭제를 확인하면 DELETE 요청을 보내고 성공한 뒤 원래 목록으로 이동함
            del.onclick = async () => {
                if (!confirm('게시글을 삭제하시겠습니까?'))
                    return;
                try {
                    await api(`/api/posts/${encodeURIComponent(id)}`, { method: 'DELETE' });
                    location.href = listUrl;
                }
                catch (e) {
                    notice(e.message);
                }
            };
            actions.append(edit, del);
        }
    } catch (e) {

        // 게시글 조회에 실패하면 제목 위치에 오류를 표시하고 댓글 작성 폼을 숨김
        postTitle.textContent = e.message;
        commentForm.hidden = true;
        return;
    }

    // 댓글 목록 조회는 게시글 조회와 별도로 오류를 처리함
    // 댓글만 가져오지 못한 경우에는 이미 표시한 글과 댓글 작성란을 유지함
    try {
        await loadComments();
    } catch (e) {
        notice(e.message);
    }
}

// ============================================================
// 댓글 목록 조회와 출력
// ============================================================

// 글 번호로 댓글 목록을 다시 요청하고 이전에 표시한 댓글을 모두 제거함
// 작성, 수정, 삭제 이후에도 같은 함수를 사용해 최신 목록을 표시함
async function loadComments() {
    const list = await api(`/api/posts/${encodeURIComponent(id)}/comments`);
    container.replaceChildren();

    // 댓글이 없으면 안내 문구를 추가하고 반복문을 실행하기 전에 종료함
    if (!list.length) {
        const p = document.createElement('p');
        p.className = 'meta';
        p.textContent = '아직 댓글이 없습니다.';
        container.append(p);
        return;
    }

    // 댓글마다 하나의 영역을 만들고 작성자, 작성 시각, 본문을 순서대로 추가함
    for (const c of list) {
        const node = document.createElement('div');
        node.className = 'comment';
        const head = document.createElement('div');
        head.className = 'comment-head';
        head.textContent = `${c.userName} · ${formatDate(c.createdAt)}`;
        const text = document.createElement('p');
        text.textContent = c.content;
        node.append(head, text);

        // ============================================================
        // 댓글 작성자 확인과 수정 및 삭제
        // ============================================================

        // 게시글 작성자와 댓글 작성자는 서로 다를 수 있음
        // 각 댓글의 userId와 현재 회원 번호가 일치할 때만 해당 댓글의 버튼을 표시함
        if (user && user.id === c.userId) {
            const edit = document.createElement('button');
            edit.type = 'button';
            edit.className = 'link';
            edit.textContent = '댓글 수정';

            // 기존 댓글을 수정 창의 기본값으로 사용함
            // 입력을 취소했거나 내용에 변화가 없으면 수정 요청을 생략함
            edit.onclick = async () => {
                const content = prompt('수정할 댓글을 입력하세요.', c.content);
                if (content === null || content === c.content) return;
                try {

                    // PUT /api/comments/댓글번호로 변경된 내용을 전송함
                    // 성공하면 현재 게시글의 댓글 목록을 다시 조회함
                    await api(`/api/comments/${encodeURIComponent(c.id)}`, {
                        method: 'PUT', body: { content }
                    });
                    await loadComments();
                    notice('댓글을 수정했습니다.', true);
                } catch (error) { notice(error.message); }
            };
            node.append(edit);
            const b = document.createElement('button');
            b.className = 'link';
            b.textContent = '댓글 삭제';

            // 삭제 확인 후 DELETE /api/comments/댓글번호로 해당 댓글 한 건을 삭제함
            // 삭제에 성공하면 게시글은 그대로 두고 댓글 목록만 갱신함
            b.onclick = async () => {
                if (!confirm('댓글을 삭제하시겠습니까?'))
                    return;
                try {
                    await api(`/api/comments/${encodeURIComponent(c.id)}`, { method: 'DELETE' });
                    await loadComments();
                }
                catch (e) {
                    notice(e.message);
                }
            };
            node.append(b);
        }
        container.append(node);
    }
}

// ============================================================
// 댓글 등록과 중복 제출 방지
// ============================================================

// 댓글 등록 | 어느 글에 작성하는지 구분할 게시글 번호 사용
// 수정과 삭제 | 이미 작성한 댓글을 구분할 댓글 번호 사용
commentForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    const form = e.currentTarget;
    const submit = form.querySelector('button[type="submit"]');

    // 글을 불러오기 전이거나 이전 등록 요청을 처리 중이면 추가 요청을 보내지 않음
    if (form.hidden || submit.disabled) return;
    submit.disabled = true;
    try {

        // POST /api/posts/글번호/comments로 입력한 내용을 전송함
        // 등록에 성공한 뒤 입력란을 비우고 새 댓글이 포함된 목록을 다시 조회함
        await api(`/api/posts/${encodeURIComponent(id)}/comments`, { method: 'POST', body: { content: form.elements.content.value } });
        form.reset();
        notice('댓글을 등록했습니다.', true);
        await loadComments();
    }
    catch (err) {
        notice(err.message);
    } finally {

        // 요청의 성공 여부와 관계없이 finally에서 제출 버튼을 다시 활성화함
        submit.disabled = false;
    }
});

// 댓글 등록 이벤트를 연결한 뒤 현재 주소의 게시글 조회를 시작함
load();
