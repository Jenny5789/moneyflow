package com.demo2.controller;

import com.demo2.common.LoginUser;
import com.demo2.common.SessionConst;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.SessionAttribute;

/**
 * 시작 화면 컨트롤러.
 * Controller가 문자열 "index"를 돌려주면 templates/index.html 을 화면으로 보여줘요.
 */
@Controller
public class HomeController {

    @GetMapping("/")
    public String home(@SessionAttribute(name = SessionConst.LOGIN_USER, required = false) LoginUser loginUser) {
        // HomeController : 로그인 상태일 때 "home" 대신 대시보드로 이동
        if (loginUser != null) {
            return "redirect:/dashboard";   // 로그인 O → 대시보드로 이동
        }
        return "index";         // 로그인 X → 시작 화면
    }
}