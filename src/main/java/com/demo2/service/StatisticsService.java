package com.demo2.service;

import com.demo2.common.ApiException;
import com.demo2.domain.Budget;
import com.demo2.dto.CategoryStat;
import com.demo2.dto.DailyTotal;
import com.demo2.dto.MonthlyTotal;
import com.demo2.dto.SummaryResponse;
import com.demo2.mapper.StatisticsMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StatisticsService {

    private final StatisticsMapper statisticsMapper;
    private final BudgetService budgetService;

    /** 대시보드 요약: 수입·지출·순수익 + 예산 사용률 */
    public SummaryResponse summary(Long userId, int year, int month) {
        YearMonth ym = YearMonth.of(year, month);          // 13월처럼 없는 달이면 여기서 오류(400)
        LocalDate start = ym.atDay(1);
        MonthlyTotal total = statisticsMapper.sumByPeriod(userId, start, start.plusMonths(1));

        long income = total.getTotalIncome();
        long expense = total.getTotalExpense();

        Budget budget = budgetService.find(userId, ym.toString());     // YearMonth.toString() → "2026-12"
        Long budgetAmount = null;
        Integer usageRate = null;
        String status = "NONE";
        if (budget != null && budget.getTargetAmount() > 0) {
            budgetAmount = budget.getTargetAmount();
            usageRate = (int) Math.round(expense * 100.0 / budgetAmount);
            if (expense > budgetAmount) {
                status = "OVER";                 // 100% 초과 → 빨간색
            } else if (expense * 100 >= budgetAmount * 80) {
                status = "WARNING";              // 80% 이상 → 주황색
            } else {
                status = "OK";
            }
        }

        return new SummaryResponse(year, month, income, expense, income - expense, budgetAmount, usageRate, status);
    }

    /** 캘린더: 그 달의 날짜별 수입·지출 합계 */
    public List<DailyTotal> calendar(Long userId, int year, int month) {
        LocalDate start = YearMonth.of(year, month).atDay(1);
        return statisticsMapper.sumByDay(userId, start, start.plusMonths(1));
    }

    /** 카테고리별 비중: 합계와 % */
    public List<CategoryStat> byCategory(Long userId, int year, int month, String type) {
        if (!"INCOME".equals(type) && !"EXPENSE".equals(type)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "type 은 INCOME 또는 EXPENSE 입니다.");
        }
        LocalDate start = YearMonth.of(year, month).atDay(1);
        List<CategoryStat> stats = statisticsMapper.sumByCategory(userId, type, start, start.plusMonths(1));

        long sum = 0;
        for (CategoryStat stat : stats) {
            sum += stat.getTotalAmount();
        }
        for (CategoryStat stat : stats) {
            stat.setRatio((int) Math.round(stat.getTotalAmount() * 100.0 / sum));
        }
        return stats;
    }

    /**
     * 최근 6개월 추이: 선택한 달을 포함해 6달의 수입·지출 합계.
     * 이미 만든 sumByPeriod 를 달마다 한 번씩 재사용해요 (거래가 없는 달도 0으로 나와요).
     */
    public List<MonthlyTotal> trends(Long userId, int year, int month) {
        YearMonth last = YearMonth.of(year, month);
        List<MonthlyTotal> result = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            YearMonth ym = last.minusMonths(i);
            LocalDate start = ym.atDay(1);
            MonthlyTotal total = statisticsMapper.sumByPeriod(userId, start, start.plusMonths(1));
            total.setMonth(ym.toString());
            result.add(total);
        }
        return result;
    }
}