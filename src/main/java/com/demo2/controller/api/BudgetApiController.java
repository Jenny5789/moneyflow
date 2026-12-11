package com.demo2.controller.api;

import com.demo2.common.ApiResponse;
import com.demo2.common.LoginUser;
import com.demo2.common.SessionConst;
import com.demo2.domain.Budget;
import com.demo2.dto.BudgetRequest;
import com.demo2.service.BudgetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

/**
 * 월 예산 REST API
 */
@RestController
@RequestMapping("/api/budgets")
@RequiredArgsConstructor
public class BudgetApiController {

    private final BudgetService budgetService;

    /** GET /api/budgets?month=2026-12 → 예산이 없으면 data 가 null */
    @GetMapping
    public ApiResponse<Budget> get(@SessionAttribute(SessionConst.LOGIN_USER) LoginUser loginUser,
                                   @RequestParam String month) {
        return ApiResponse.ok(budgetService.find(loginUser.id(), month));
    }

    /** PUT /api/budgets  { budgetMonth: "2026-12", targetAmount: 900000 } */
    @PutMapping
    public ApiResponse<Budget> save(@SessionAttribute(SessionConst.LOGIN_USER) LoginUser loginUser,
                                    @Valid @RequestBody BudgetRequest request) {
        return ApiResponse.ok(budgetService.save(loginUser.id(), request), "예산을 저장했습니다.");
    }
}