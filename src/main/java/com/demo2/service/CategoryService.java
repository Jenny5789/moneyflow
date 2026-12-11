package com.demo2.service;

import com.demo2.common.ApiException;
import com.demo2.domain.Category;
import com.demo2.dto.CategoryRequest;
import com.demo2.mapper.CategoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryMapper categoryMapper;

    public List<Category> findAll(Long userId, String type) {
        return categoryMapper.findByUserId(userId, type);
    }

    public Category create(Long userId, CategoryRequest request) {
        Category category = new Category(userId, request.name(), request.type(), request.colorCode());
        categoryMapper.insert(category);
        return category;
    }

    public Category update(Long userId, Long id, CategoryRequest request) {
        Category category = getOwned(userId, id);
        category.setName(request.name());
        category.setType(request.type());
        category.setColorCode(request.colorCode());
        categoryMapper.update(category);
        return category;
    }

    public void delete(Long userId, Long id) {
        getOwned(userId, id);
        categoryMapper.delete(id);
    }

    /**
     * 내 카테고리가 맞는지 확인하고 돌려줘요.
     * 다른 사람의 id를 넣어 수정·삭제하는 것을 막는 중요한 검사예요.
     */
    public Category getOwned(Long userId, Long id) {
        Category category = categoryMapper.findById(id);
        if (category == null || !category.getUserId().equals(userId)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "카테고리를 찾을 수 없습니다.");
        }
        return category;
    }
}