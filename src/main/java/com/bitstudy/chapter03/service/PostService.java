package com.bitstudy.chapter03.service;

import com.bitstudy.chapter03.dto.PostListResponse;
import com.bitstudy.chapter03.dto.PostPageResponse;
import com.bitstudy.chapter03.dto.PostResponse;
import com.bitstudy.chapter03.dto.PostRequest;
import com.bitstudy.chapter03.entity.User;
import com.bitstudy.chapter03.entity.Post;
import com.bitstudy.chapter03.exception.ApiException;
import com.bitstudy.chapter03.repository.UserRepository;
import com.bitstudy.chapter03.repository.PostRepository;
import com.bitstudy.chapter03.repository.CommentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;


// ============================================================
// 게시글 처리에 필요한 저장소
// ============================================================

// UserRepository    | 글을 등록할 회원 조회
// PostRepository    | 게시글 조회, 등록, 수정, 삭제
// CommentRepository | 원글 삭제 시 해당 글에 달린 댓글 삭제
@Service
public class PostService {
    private final UserRepository userRepository;
    private final PostRepository postRepository;

    private final CommentRepository commentRepository;

    public PostService(UserRepository userRepository, PostRepository postRepository, CommentRepository commentRepository) {
        this.userRepository = userRepository;
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
    }


    // ============================================================
    // 게시글 목록 조회와 검색
    // ============================================================

    // 조회용 트랜잭션 안에서 검색 조건에 맞는 글을 찾고 목록용 응답 객체를 생성함
    @Transactional(readOnly = true)
    public PostPageResponse list(

            // 0부터 시작하는 페이지 번호
            int page,

            // 한 페이지에 조회할 최대 게시글 수
            int size,

            // 제목 또는 본문에서 찾을 검색어
            String keyword,

            // 검색 범위는 제목과 본문 전체, 제목만, 본문만으로 구분함
            String searchType,

            // 조회한 글을 최신순 또는 오래된 순으로 정렬함
            String sort
    ) {

        // 페이지 번호는 0 이상, 페이지 크기는 1 이상 100 이하로 제한함
        // 검색 범위와 정렬 조건도 정해진 값 중 하나인지 검사함
        if(page < 0 || size < 1 || size > 100
            || !Set.of("all", "title","content").contains(searchType)
            || !Set.of("latest", "oldest").contains(sort)
        ) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "INVALID_QUERY",
                    "페이지 조건 잘못됨"
            );
        }

        // 정렬 기준은 글 번호인 id를 사용함
        // oldest는 작은 번호부터 오름차순으로, latest는 큰 번호부터 내림차순으로 정렬함
        Sort order = sort.equals("oldest")? Sort.by("id").ascending() : Sort.by("id").descending();

        // 검색어가 null이면 빈 문자열을 사용함
        // 값이 있으면 앞뒤 공백을 제거하고 실행 환경의 언어 설정과 무관하게 소문자로 변환함
        String term = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);

        // 페이지 번호, 크기, 정렬 조건을 PageRequest에 묶어 저장소에 전달함
        PageRequest pageable = PageRequest.of(page, size, order);

        Page<Post> found;

        // 검색어가 없으면 검색 조건 없이 요청한 페이지에 해당하는 글만 조회함
        if(term.isEmpty()) {
            found = postRepository.findAll(pageable);
        }

        // 제목에 검색어가 포함된 글만 조회함
        else if(searchType.equals("title")) {
            found = postRepository.findByTitleContainingIgnoreCase(term, pageable);
        }

        // 본문에 검색어가 포함된 글만 조회함
        else if(searchType.equals("content")) {
            found = postRepository.findByContentContainingIgnoreCase(term, pageable);
        }

        // 전체 검색은 제목과 본문에 각각 같은 검색어를 사용함
        // 두 항목 중 한 곳에만 검색어가 있어도 조회함
        else {
            found = postRepository.findByTitleContainingIgnoreCaseOrContentContainingIgnoreCase(term, term, pageable);
        }

        // 조회한 Post 객체를 한 건씩 목록에 필요한 항목만 담은 PostListResponse로 변환함
        List<PostListResponse> content = new ArrayList<>();
        for(Post post:found.getContent()) {
            content.add(PostListResponse.from(post));
        }

        // 현재 페이지의 목록과 전체 검색 결과의 건수를 구분함
        // 예를 들어 105건을 10건씩 조회하면 마지막 11페이지의 content에는 5건이 담김
        // 마지막 페이지에서도 totalElements는 105, totalPages는 11로 유지됨
        return new PostPageResponse(
                content, page, size,
                found.getTotalElements(),
                found.getTotalPages(),
                found.isFirst(),
                found.isLast());
    }


    // ============================================================
    // 게시글 상세 조회
    // ============================================================

    // 글 번호로 게시글을 찾고 본문과 수정일을 포함한 상세 화면용 응답으로 변환함
    @Transactional(readOnly = true)
    public PostResponse get(Long id) {
        return PostResponse.from(find(id));
    }


    // ============================================================
    // 새 게시글 등록
    // ============================================================

    // 회원 조회, 제목 검사, 글 저장을 같은 트랜잭션에서 처리함
    @Transactional
    public PostResponse create(PostRequest request, Long userId) {

        // 세션에서 가져온 회원 번호로 작성자를 조회함
        // 해당 회원을 찾지 못하면 HTTP 401로 처리함
        User user = userRepository.findById(userId)
                .orElseThrow(
                        ()-> new ApiException(
                                HttpStatus.UNAUTHORIZED,
                                "AUTH_REQUIRED",
                                "로그인이 필요합니다."
                        )
                );

        // 등록과 수정에서 같은 기준으로 제목의 길이를 확인함
        checkTitle(request.title());

        // 제목, 본문, 조회한 회원 객체로 새 Post를 만들어 저장함
        Post post = postRepository.save(
                new Post(
                        request.title(), request.content(), user
                )
            );

        // 저장할 때 부여된 글 번호를 포함한 응답을 반환함
        return PostResponse.from(post);
    }


    // ============================================================
    // 게시글 수정
    // ============================================================

    // 수정할 글 조회, 작성자 확인, 제목 길이 검사 순서로 처리함
    @Transactional
    public PostResponse edit(
            Long bno, PostRequest request, Long userId) {

        Post post = find(bno);

        owner(post, userId);

        checkTitle(request.title());

        // 조회한 게시글의 제목과 본문을 변경함
        // 트랜잭션 안에서 JPA가 관리하는 엔티티이므로 변경 사항을 자동으로 감지함
        post.edit(request.title(), request.content());

        // 응답을 만들기 전에 flush로 변경 사항을 DB에 반영함
        // 실제 수정이 있으면 @PreUpdate에서 갱신한 수정 시각도 응답에 포함됨
        // 변경 내용은 트랜잭션이 커밋되면 확정됨
        postRepository.flush();

        return PostResponse.from(post);
    }


    // ============================================================
    // 게시글과 댓글 삭제
    // ============================================================

    // 삭제할 글을 조회하고 로그인한 회원이 작성자인지 확인함
    @Transactional
    public void delete(Long bno, Long userId) {

        Post post = find(bno);
        owner(post, userId);

        // comments.post_id가 posts.id를 외래 키로 참조함
        // 예를 들어 7번 글에 댓글 3개가 달려 있으면 댓글 3개를 먼저 삭제하고 원글을 삭제함
        // 두 삭제 작업은 하나의 트랜잭션으로 처리함
        commentRepository.deleteByPostId(bno);

        postRepository.delete(post);
    }


    // ============================================================
    // 게시글 등록, 수정, 삭제에 사용하는 공통 메서드
    // ============================================================

    // 제목 앞뒤의 공백을 제거한 뒤 길이가 2자 이상 100자 이하인지 검사함
    private void checkTitle(String title) {
        int length = title.trim().length();
        if(length < 2 || 100 < length) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "VALIDATION_ERROR",
                    "제목은 2~100자 여야함"
            );
        }
    }

    // 글을 작성한 회원과 로그인한 회원의 번호가 다르면 HTTP 403으로 처리함
    private void owner(Post post, Long userId) {
        if(!post.getUser().getId().equals(userId)) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "NOT_OWNER",
                    "작성자만 변경 가능"
            );
        }
    }

    // 글 번호로 조회한 결과가 없으면 HTTP 404에 해당하는 예외를 던짐
    private Post find(Long bno) {
        return postRepository.findById(bno)
                .orElseThrow(
                        ()->new ApiException(
                                HttpStatus.NOT_FOUND,
                                "POST_NOT_FOUND",
                                "게시글을 찾을 수 없습니다."
                        )
                );
    }
}
