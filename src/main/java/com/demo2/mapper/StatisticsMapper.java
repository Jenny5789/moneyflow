package com.demo2.mapper;

import com.demo2.dto.CategoryStat;
import com.demo2.dto.DailyTotal;
import com.demo2.dto.MonthlyTotal;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

/**
 * 통계(합계·집계) SQL
 */
@Mapper
public interface StatisticsMapper {

    /** 기간 안의 수입 합계, 지출 합계 */
    MonthlyTotal sumByPeriod(@Param("userId") Long userId,
                             @Param("startDate") LocalDate startDate,
                             @Param("endDate") LocalDate endDate);

    /** 기간 안의 날짜별 수입·지출 합계 (거래가 있는 날만) */
    List<DailyTotal> sumByDay(@Param("userId") Long userId,
                              @Param("startDate") LocalDate startDate,
                              @Param("endDate") LocalDate endDate);

    /** 기간 안의 카테고리별 합계 (금액이 큰 순서) */
    List<CategoryStat> sumByCategory(@Param("userId") Long userId,
                                     @Param("type") String type,
                                     @Param("startDate") LocalDate startDate,
                                     @Param("endDate") LocalDate endDate);
}