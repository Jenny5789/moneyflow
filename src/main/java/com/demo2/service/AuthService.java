package com.demo2.service;

import com.demo2.common.ApiException;
import com.demo2.common.LoginUser;
import com.demo2.domain.Category;
import com.demo2.domain.PaymentMethod;
import com.demo2.domain.User;
import com.demo2.dto.LoginRequest;
import com.demo2.dto.SignupRequest;
import com.demo2.mapper.CategoryMapper;
import com.demo2.mapper.PaymentMethodMapper;
import com.demo2.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 회원가입 / 로그인 처리
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;
    private final CategoryMapper categoryMapper;
    private final PaymentMethodMapper paymentMethodMapper;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * 회원가입: 회원 저장 + 기본 카테고리·결제수단 자동 생성.
     * 하나라도 실패하면 전부 취소되도록 @Transactional 을 붙여요.
     */
    @Transactional
    public Long signup(SignupRequest request) {
        if (userMapper.countByEmail(request.email()) > 0) {
            throw new ApiException(HttpStatus.CONFLICT, "이미 사용 중인 이메일입니다.");
        }

        User user = new User();
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));   // 비밀번호는 암호화해서 저장
        user.setNickname(request.nickname());
        userMapper.insert(user);                                        // 실행 후 user.getId()에 새 id가 들어와요

        createDefaultData(user.getId());
        return user.getId();
    }

    /** 로그인: 이메일로 회원을 찾고, 비밀번호가 맞는지 확인 */
    public LoginUser login(LoginRequest request) {
        User user = userMapper.findByEmail(request.email());
        if (user == null || !passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "이메일 또는 비밀번호가 올바르지 않습니다.");
        }
        return new LoginUser(user.getId(), user.getEmail(), user.getNickname());
    }

    /** 처음 가입한 회원이 바로 쓸 수 있게 기본 카테고리와 '현금'·'카드' 결제수단을 만들어요 */
    private void createDefaultData(Long userId) {
        List<Category> categories = List.of(
                new Category(userId, "식비", "EXPENSE", "#EF4444"),
                new Category(userId, "교통", "EXPENSE", "#3B82F6"),
                new Category(userId, "주거", "EXPENSE", "#8B5CF6"),
                new Category(userId, "쇼핑", "EXPENSE", "#F59E0B"),
                new Category(userId, "문화·여가", "EXPENSE", "#10B981"),
                new Category(userId, "기타", "EXPENSE", "#6B7280"),
                new Category(userId, "급여", "INCOME", "#2563EB"),
                new Category(userId, "용돈", "INCOME", "#14B8A6"),
                new Category(userId, "기타수입", "INCOME", "#64748B"));
        for (Category category : categories) {
            categoryMapper.insert(category);
        }

        paymentMethodMapper.insert(new PaymentMethod(userId, "현금", "CASH"));
        paymentMethodMapper.insert(new PaymentMethod(userId, "카드", "CREDIT_CARD"));
    }
}