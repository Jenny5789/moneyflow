package com.demo2.controller.api;

import com.demo2.common.ApiResponse;
import com.demo2.common.LoginUser;
import com.demo2.common.SessionConst;
import com.demo2.domain.Category;
import com.demo2.dto.CategoryRequest;
import com.demo2.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

import java.util.List;

/**
 * 카테고리 REST API
 * @SessionAttribute 로 세션에 저장된 로그인 정보를 바로 받아요.
 */
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryApiController {

    private final CategoryService categoryService;

    /** GET /api/categories?type=EXPENSE */
    @GetMapping
    public ApiResponse<List<Category>> list(@SessionAttribute(SessionConst.LOGIN_USER) LoginUser loginUser,
                                            @RequestParam(required = false) String type) {
        return ApiResponse.ok(categoryService.findAll(loginUser.id(), type));
    }

    /** POST /api/categories  { name, type, colorCode } */
    @PostMapping
    public ResponseEntity<ApiResponse<Category>> create(@SessionAttribute(SessionConst.LOGIN_USER) LoginUser loginUser,
                                                        @Valid @RequestBody CategoryRequest request) {
        Category saved = categoryService.create(loginUser.id(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(saved, "카테고리를 추가했습니다."));
    }

    /** PUT /api/categories/{id} */
    @PutMapping("/{id}")
    public ApiResponse<Category> update(@SessionAttribute(SessionConst.LOGIN_USER) LoginUser loginUser,
                                        @PathVariable Long id,
                                        @Valid @RequestBody CategoryRequest request) {
        return ApiResponse.ok(categoryService.update(loginUser.id(), id, request), "카테고리를 수정했습니다.");
    }

    /** DELETE /api/categories/{id} */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@SessionAttribute(SessionConst.LOGIN_USER) LoginUser loginUser,
                                    @PathVariable Long id) {
        categoryService.delete(loginUser.id(), id);
        return ApiResponse.ok(null, "카테고리를 삭제했습니다.");
    }
}