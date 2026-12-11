package com.demo2.controller;

import com.demo2.common.LoginUser;
import com.demo2.common.SessionConst;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.SessionAttribute;

/**
 * 모든 화면에서 ${loginUser} 를 쓸 수 있게 Model에 넣어 줘요.
 * (상단 바에 "OOO님"을 표시할 때 사용)
 */
@ControllerAdvice(assignableTypes = {HomeController.class, PageController.class})
public class LoginUserModelAdvice {

    @ModelAttribute("loginUser")
    public LoginUser loginUser(@SessionAttribute(name = SessionConst.LOGIN_USER, required = false) LoginUser loginUser) {
        return loginUser;
    }
}