package com.demo2.controller.api;

import com.demo2.common.ApiResponse;
import com.demo2.common.LoginUser;
import com.demo2.common.SessionConst;
import com.demo2.dto.LoginRequest;
import com.demo2.dto.SignupRequest;
import com.demo2.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

/**
 * 회원가입 / 로그인 / 로그아웃 REST API
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthApiController {

    private final AuthService authService;

    /** POST /api/auth/signup  { email, password, nickname } */
    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<Long>> signup(@Valid @RequestBody SignupRequest request) {
        Long userId = authService.signup(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(userId, "회원가입이 완료되었습니다."));
    }

    /** POST /api/auth/login  { email, password } → 성공하면 세션에 로그인 정보 저장 */
    @PostMapping("/login")
    public ApiResponse<LoginUser> login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        LoginUser loginUser = authService.login(request);

        HttpSession session = httpRequest.getSession();   // 세션이 없으면 새로 만들어요
        httpRequest.changeSessionId();                    // 보안: 로그인할 때 세션 ID를 새로 바꿔요
        session.setAttribute(SessionConst.LOGIN_USER, loginUser);
        return ApiResponse.ok(loginUser, "로그인되었습니다.");
    }

    /** POST /api/auth/logout → 세션 삭제 */
    @PostMapping("/logout")
    public ApiResponse<Void> logout(HttpServletRequest httpRequest) {
        HttpSession session = httpRequest.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return ApiResponse.ok(null, "로그아웃되었습니다.");
    }

    /** GET /api/auth/me → 지금 로그인한 사람 정보 */
    @GetMapping("/me")
    public ApiResponse<LoginUser> me(@SessionAttribute(SessionConst.LOGIN_USER) LoginUser loginUser) {
        return ApiResponse.ok(loginUser);
    }
}