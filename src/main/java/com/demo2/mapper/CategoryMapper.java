package com.demo2.mapper;

import com.demo2.domain.Category;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CategoryMapper {

    /** type 이 null이면 전체, 'INCOME'/'EXPENSE'면 그 종류만 */
    List<Category> findByUserId(@Param("userId") Long userId, @Param("type") String type);

    Category findById(Long id);

    void insert(Category category);

    void update(Category category);

    void delete(Long id);
}