// ============================================================
// 게시글 목록의 검색 조건 복원
// ============================================================

// 검색 폼, 게시글이 표시될 표의 본문, 페이지 버튼 영역을 id로 조회함
import { api, notice, formatDate } from './common/api.js';
const form = document.querySelector('#search-form'), body = document.querySelector('#posts-body'), pages = document.querySelector('#pages');

// URLSearchParams로 현재 주소에서 검색어, 검색 범위, 정렬 기준을 읽어 폼에 채움
// 예를 들어 keyword=MySQL&searchType=title이면 제목에서 MySQL을 검색함
const search = new URLSearchParams(location.search);
for (const key of ['keyword', 'searchType', 'sort'])
    if (search.has(key))
        form.elements[key].value = search.get(key);

// 화면의 페이지 번호는 1부터, 서버에 전달할 page 값은 0부터 시작함
// 페이지 번호가 없거나 음수이면 첫 페이지인 0으로 설정함
let page = Math.max(0, Number(search.get('page') || 0) || 0);

// ============================================================
// 목록 조회와 응답 순서 관리
// ============================================================

// 검색 요청을 보낼 때마다 번호를 하나씩 증가시킴
// latestRequest | 가장 최근에 보낸 요청의 번호
// requestId     | 현재 load 함수에서 보낸 요청의 번호
let latestRequest = 0;
async function load() {
    const requestId = ++latestRequest;

    // 한 페이지에 게시글 10개씩 조회하도록 size를 설정함
    // replaceState로 페이지를 새로 열지 않고 현재 주소에 검색 조건과 페이지 번호를 반영함
    const q = new URLSearchParams({ page: String(page), size: '10', keyword: form.elements.keyword.value, searchType: form.elements.searchType.value, sort: form.elements.sort.value });
    history.replaceState(null, '', `/posts.html?${q}`);
    try {

        // 예를 들어 두 번째 검색 결과가 먼저 도착하면 뒤늦게 도착한 첫 번째 결과는 무시함
        // 최신 요청이 성공하면 이전 오류 메시지와 표의 본문, 페이지 버튼을 비움
        const data = await api('/api/posts?' + q);
        if (requestId !== latestRequest) return;
        notice('');
        body.replaceChildren();
        pages.replaceChildren();

        // ============================================================
        // 게시글 목록 출력
        // ============================================================

        // 검색 결과가 없으면 번호, 제목, 작성자, 작성일 네 칸을 하나로 합쳐 안내 문구를 표시함
        if (!data.content.length) {
            const tr = document.createElement('tr'), td = document.createElement('td');
            td.colSpan = 4;
            td.textContent = '게시글이 없습니다.';
            tr.append(td);
            body.append(tr);
        }

        // 게시글 하나마다 tr을 만들고 posts.html의 열 순서에 맞춰 td를 추가함
        for (const post of data.content) {
            const tr = document.createElement('tr');
            const fields = [post.id, post.title, post.userName, formatDate(post.createdAt)];
            fields.forEach((value, i) => {
                const td = document.createElement('td');

                // 배열의 인덱스는 0부터 시작하므로 i가 1이면 두 번째 칸인 제목에 해당함
                // 상세 화면에서 같은 목록으로 돌아갈 수 있도록 글 번호와 검색 조건을 링크에 포함함
                if (i === 1) {
                    const a = document.createElement('a');
                    a.href = `/post-detail.html?id=${encodeURIComponent(post.id)}&${q}`;
                    a.textContent = value;
                    td.append(a);
                }
                else
                    td.textContent = value;
                tr.append(td);
            });
            body.append(tr);
        }

        // ============================================================
        // 페이지 이동 버튼 생성
        // ============================================================

        // label    | 버튼에 표시할 글자
        // target   | 이동할 페이지의 내부 번호
        // disabled | 이동할 수 없을 때 버튼 비활성화
        // active   | 현재 페이지에 색상을 적용할지 결정함
        const add = (label, target, disabled = false, active = false) => {
            const b = document.createElement('button');
            b.type = 'button';
            b.textContent = label;
            b.disabled = disabled;
            b.classList.toggle('active', active);
            b.onclick = () => {
                page = target;
                load();
            };
            pages.append(b);
        };

        // 페이지를 다섯 개씩 묶고 현재 묶음의 첫 번호를 구함
        // 예를 들어 화면의 6페이지는 page=5이므로 Math.floor(5 / 5) * 5의 결과는 5임
        const startPage = Math.floor(page / 5) * 5;

        // endPage는 반복문에 포함하지 않을 끝 번호로 전체 페이지 수를 넘지 않게 설정함
        // 예를 들어 글 105개를 10개씩 표시할 때 마지막 묶음은 startPage=10, endPage=11임
        const endPage = Math.min(startPage + 5, data.totalPages);

        // 이전 묶음의 첫 페이지로 이동함. 첫 묶음에서는 이전 버튼을 비활성화함
        add('이전', Math.max(0, startPage - 5), startPage === 0);

        // 화면에는 i + 1을 표시하고 서버에는 i를 보냄
        // 내부 번호 5부터 9까지는 화면에서 6페이지부터 10페이지까지에 해당함
        for (let i = startPage; i < endPage; i++) {
            add(String(i + 1), i, false, i === page);
        }

        // 다음 묶음의 첫 번호는 현재 묶음의 endPage임
        // endPage가 전체 페이지 수와 같으면 다음 버튼을 비활성화함
        add('다음', endPage, endPage >= data.totalPages);

    }
    catch (err) {

        // 앞선 요청에서 발생한 오류가 최신 검색 결과를 지우지 않도록 요청 번호를 다시 비교함
        // 최신 요청의 실패일 때만 표에 안내 문구를 표시하고 페이지 버튼을 제거함
        if (requestId !== latestRequest) return;
        pages.replaceChildren();
        body.replaceChildren();
        const tr = document.createElement('tr'), td = document.createElement('td');
        td.colSpan = 4;
        td.textContent = '데이터를 불러올 수 없습니다.';
        tr.append(td);
        body.append(tr);
        notice(err.message);
    }
}

// ============================================================
// 새 검색과 최초 조회
// ============================================================

// 새 검색 조건에는 이전의 페이지 번호가 맞지 않을 수 있으므로 첫 페이지부터 다시 조회함
form.addEventListener('submit', e => {
    e.preventDefault();
    page = 0;
    load();
});

// 목록 화면이 처음 열렸을 때 주소에서 복원한 조건으로 목록을 한 번 조회함
load();
