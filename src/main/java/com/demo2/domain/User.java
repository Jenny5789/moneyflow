package com.demo2.domain;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/** users 테이블 한 줄 */
@Getter
@Setter
public class User {
    private Long id;
    private String email;
    private String password;     // BCrypt로 암호화된 값
    private String nickname;
    private LocalDateTime createdAt;
}