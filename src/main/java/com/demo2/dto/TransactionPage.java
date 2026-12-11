package com.demo2.dto;

import com.demo2.domain.Transaction;

import java.util.List;

/** 거래 목록 한 페이지 + 페이지 정보 */
public record TransactionPage(
        List<Transaction> items,
        int page,
        int size,
        long totalCount,
        int totalPages
) {
}