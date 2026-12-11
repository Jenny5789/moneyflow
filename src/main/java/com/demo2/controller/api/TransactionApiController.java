package com.demo2.controller.api;

import com.demo2.common.ApiResponse;
import com.demo2.common.LoginUser;
import com.demo2.common.SessionConst;
import com.demo2.domain.Transaction;
import com.demo2.dto.TransactionPage;
import com.demo2.dto.TransactionRequest;
import com.demo2.dto.TransactionSearch;
import com.demo2.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

/**
 * 거래 내역 REST API
 */
@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionApiController {

    private final TransactionService transactionService;

    /** GET /api/transactions?year=2026&month=12&type=EXPENSE&categoryId=1&keyword=점심&page=1&size=10 */
    @GetMapping
    public ApiResponse<TransactionPage> list(@SessionAttribute(SessionConst.LOGIN_USER) LoginUser loginUser,
                                             @Valid @ModelAttribute TransactionSearch search) {
        search.setUserId(loginUser.id());    // 주소에 userId를 넣어도 무시하고 항상 '내' 것만 검색
        return ApiResponse.ok(transactionService.search(search));
    }

    /** GET /api/transactions/{id} */
    @GetMapping("/{id}")
    public ApiResponse<Transaction> detail(@SessionAttribute(SessionConst.LOGIN_USER) LoginUser loginUser,
                                           @PathVariable Long id) {
        return ApiResponse.ok(transactionService.findOne(loginUser.id(), id));
    }

    /** POST /api/transactions */
    @PostMapping
    public ResponseEntity<ApiResponse<Transaction>> create(@SessionAttribute(SessionConst.LOGIN_USER) LoginUser loginUser,
                                                           @Valid @RequestBody TransactionRequest request) {
        Transaction saved = transactionService.create(loginUser.id(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(saved, "저장되었습니다."));
    }

    /** PUT /api/transactions/{id} */
    @PutMapping("/{id}")
    public ApiResponse<Transaction> update(@SessionAttribute(SessionConst.LOGIN_USER) LoginUser loginUser,
                                           @PathVariable Long id,
                                           @Valid @RequestBody TransactionRequest request) {
        return ApiResponse.ok(transactionService.update(loginUser.id(), id, request), "저장되었습니다.");
    }

    /** DELETE /api/transactions/{id} */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@SessionAttribute(SessionConst.LOGIN_USER) LoginUser loginUser,
                                    @PathVariable Long id) {
        transactionService.delete(loginUser.id(), id);
        return ApiResponse.ok(null, "삭제되었습니다.");
    }
}