package com.demo2.common;

import java.io.Serializable;

/**
 * 세션에 저장하는 "로그인한 사람" 정보. (비밀번호는 넣지 않아요)
 */
public record LoginUser(Long id, String email, String nickname) implements Serializable {
}