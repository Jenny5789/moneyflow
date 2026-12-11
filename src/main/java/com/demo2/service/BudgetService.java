package com.demo2.service;

import com.demo2.domain.Budget;
import com.demo2.dto.BudgetRequest;
import com.demo2.mapper.BudgetMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BudgetService {

    private final BudgetMapper budgetMapper;

    /** 그 달 예산 (없으면 null) */
    public Budget find(Long userId, String budgetMonth) {
        return budgetMapper.findByMonth(userId, budgetMonth);
    }

    /**
     * 예산 저장: 그 달 예산이 이미 있으면 수정, 없으면 새로 등록 (Upsert)
     */
    @Transactional
    public Budget save(Long userId, BudgetRequest request) {
        Budget budget = budgetMapper.findByMonth(userId, request.budgetMonth());
        if (budget == null) {
            budget = new Budget();
            budget.setUserId(userId);
            budget.setBudgetMonth(request.budgetMonth());
            budget.setTargetAmount(request.targetAmount());
            budgetMapper.insert(budget);
        } else {
            budget.setTargetAmount(request.targetAmount());
            budgetMapper.update(budget);
        }
        return budget;
    }
}