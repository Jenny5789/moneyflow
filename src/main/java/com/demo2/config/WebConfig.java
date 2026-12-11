package com.demo2.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 로그인 검사 인터셉터를 어떤 주소에 적용할지 정해요.
 */
@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final LoginCheckInterceptor loginCheckInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginCheckInterceptor)
                .addPathPatterns("/**")                       // 모든 주소를 검사하되
                .excludePathPatterns(                         // 아래 주소는 로그인 없이 허용
                        "/", "/login", "/signup",
                        "/api/auth/login", "/api/auth/signup",
                        "/css/**", "/js/**", "/favicon.ico", "/error",
                        "/h2-console/**");
    }
}