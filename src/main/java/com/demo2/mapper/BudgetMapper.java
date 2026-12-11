package com.demo2.mapper;

import com.demo2.domain.Budget;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface BudgetMapper {

    Budget findByMonth(@Param("userId") Long userId, @Param("budgetMonth") String budgetMonth);

    void insert(Budget budget);

    void update(Budget budget);
}