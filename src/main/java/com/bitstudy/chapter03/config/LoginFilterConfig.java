package com.bitstudy.chapter03.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


// ============================================================
// 로그인 필터 등록 설정
// ============================================================

// LoginCheckFilter에 작성한 검사 로직을 HTTP 요청 처리 과정에 연결함
@Configuration
public class LoginFilterConfig {

    // 스프링이 매개변수에 LoginCheckFilter 빈을 주입함
    // @Bean은 메서드가 반환한 필터 등록 정보를 스프링 빈으로 관리하도록 설정함
    @Bean
    public FilterRegistrationBean<LoginCheckFilter> authRegistration(
            LoginCheckFilter filter
    ) {

        // 서블릿 컨테이너에 필터를 등록하기 위해 FilterRegistrationBean에 필터 객체를 전달함
        FilterRegistrationBean<LoginCheckFilter> registrationBean = new FilterRegistrationBean<>(filter);

        // 여기서는 적용 경로를 별도로 제한하지 않음
        // 로그인이 필요한 경로는 LoginCheckFilter의 page와 api 조건에서 구분함
        return registrationBean;
    }
}
