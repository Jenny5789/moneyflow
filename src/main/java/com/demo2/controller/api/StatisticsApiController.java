package com.demo2.controller.api;

import com.demo2.common.ApiResponse;
import com.demo2.common.LoginUser;
import com.demo2.common.SessionConst;
import com.demo2.dto.CategoryStat;
import com.demo2.dto.DailyTotal;
import com.demo2.dto.MonthlyTotal;
import com.demo2.dto.SummaryResponse;
import com.demo2.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

import java.util.List;

/**
 * 통계 REST API
 */
@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsApiController {

    private final StatisticsService statisticsService;

    /** GET /api/statistics/summary?year=2026&month=12 */
    @GetMapping("/summary")
    public ApiResponse<SummaryResponse> summary(@SessionAttribute(SessionConst.LOGIN_USER) LoginUser loginUser,
                                                @RequestParam int year,
                                                @RequestParam int month) {
        return ApiResponse.ok(statisticsService.summary(loginUser.id(), year, month));
    }

    /** GET /api/statistics/calendar?year=2026&month=12 */
    @GetMapping("/calendar")
    public ApiResponse<List<DailyTotal>> calendar(@SessionAttribute(SessionConst.LOGIN_USER) LoginUser loginUser,
                                                  @RequestParam int year,
                                                  @RequestParam int month) {
        return ApiResponse.ok(statisticsService.calendar(loginUser.id(), year, month));
    }

    /** GET /api/statistics/categories?year=2026&month=12&type=EXPENSE */
    @GetMapping("/categories")
    public ApiResponse<List<CategoryStat>> categories(@SessionAttribute(SessionConst.LOGIN_USER) LoginUser loginUser,
                                                      @RequestParam int year,
                                                      @RequestParam int month,
                                                      @RequestParam(defaultValue = "EXPENSE") String type) {
        return ApiResponse.ok(statisticsService.byCategory(loginUser.id(), year, month, type));
    }

    /** GET /api/statistics/trends?year=2026&month=12 → 2026-07 ~ 2026-12 */
    @GetMapping("/trends")
    public ApiResponse<List<MonthlyTotal>> trends(@SessionAttribute(SessionConst.LOGIN_USER) LoginUser loginUser,
                                                  @RequestParam int year,
                                                  @RequestParam int month) {
        return ApiResponse.ok(statisticsService.trends(loginUser.id(), year, month));
    }
}