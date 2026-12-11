package com.demo2.config;

import com.demo2.common.SessionConst;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 컨트롤러가 실행되기 "전에" 로그인 여부를 검사하는 문지기.
 * - 로그인 O → 통과
 * - 로그인 X → API 요청이면 401 JSON, 화면 요청이면 로그인 화면으로 이동
 */
@Component
public class LoginCheckInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        HttpSession session = request.getSession(false);   // 세션이 없으면 새로 만들지 않고 null
        if (session != null && session.getAttribute(SessionConst.LOGIN_USER) != null) {
            return true;
        }

        if (request.getRequestURI().startsWith("/api/")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"success\":false,\"data\":null,\"message\":\"로그인이 필요합니다.\"}");
        } else {
            response.sendRedirect("/login");
        }
        return false;
    }
}