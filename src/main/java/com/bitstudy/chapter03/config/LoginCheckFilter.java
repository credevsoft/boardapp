package com.bitstudy.chapter03.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Set;


// ============================================================
// 게시판 요청의 로그인 여부 확인
// ============================================================

// @Component로 필터를 스프링 빈으로 등록함
// 컨트롤러가 요청을 처리하기 전에 로그인 여부를 검사함
@Component
public class LoginCheckFilter extends OncePerRequestFilter {

    // OncePerRequestFilter가 호출하는 실제 검사 메서드
    @Override
    protected void doFilterInternal(

            // 요청 주소와 기존 로그인 세션을 확인할 때 사용
            HttpServletRequest request,

            // 화면 이동 또는 HTTP 오류 응답에 사용
            HttpServletResponse response,

            // 검사를 통과한 요청을 다음 필터나 서블릿에 전달할 때 사용
            FilterChain filterChain
    ) throws ServletException, IOException {

        // 요청 주소에서 애플리케이션의 기본 경로를 제외함
        // 예를 들어 기본 경로가 /board이면 /board/posts.html에서 /posts.html만 남김
        String path = request.getRequestURI().substring(request.getContextPath().length());

        // 로그인한 회원만 볼 수 있는 목록, 작성, 상세 화면인지 확인
        boolean page = Set.of("/posts.html", "/post-form.html" ,"/post-detail.html").contains(path);

        // 게시글과 댓글 API의 기본 경로 및 하위 경로를 정규식으로 검사함
        // /api/posts/7/comments와 /api/comments/15가 모두 해당함
        boolean api = path.matches("/api/(posts|comments)(/.*)?");

        // getSession(false)는 세션이 없으면 새로 만들지 않고 null을 반환함
        // 기존 세션에 LOGIN_USER_ID가 있어야 로그인 상태로 판단함
        HttpSession session = request.getSession(false);
        boolean loggedIn = session != null && session.getAttribute("LOGIN_USER_ID") != null;


        // ============================================================
        // 로그인하지 않은 사용자의 요청 처리
        // ============================================================

        // 화면 요청과 API 요청에 서로 다른 방식으로 응답함
        if((page || api) && !loggedIn) {

            // 화면 요청이면 로그인 페이지로 이동시킨 뒤 현재 요청 처리를 종료함
            if(page) {
                response.sendRedirect(request.getContextPath() + "/login.html");
                return;
            }

            // API 요청이면 자바스크립트에서 오류 내용을 읽을 수 있도록 HTTP 401과 JSON을 보냄
            // 한글 메시지가 깨지지 않도록 문자 인코딩을 UTF-8로 지정함
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(
                    "{\"code\":\"AUTH_REQUIRED\", \"message\":\"로그인이 필요합니다.\", \"fieldErrors\":{}}");
            return;
        }

        // 공개된 경로이거나 로그인 검사를 통과하면 다음 단계로 요청과 응답을 전달함
        filterChain.doFilter(request, response);
    }
}
