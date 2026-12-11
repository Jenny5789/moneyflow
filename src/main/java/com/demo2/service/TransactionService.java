package com.demo2.service;

import com.demo2.common.ApiException;
import com.demo2.domain.Category;
import com.demo2.domain.Transaction;
import com.demo2.dto.TransactionPage;
import com.demo2.dto.TransactionRequest;
import com.demo2.dto.TransactionSearch;
import com.demo2.mapper.TransactionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionMapper transactionMapper;
    private final CategoryService categoryService;
    private final PaymentMethodService paymentMethodService;

    /** 조건에 맞는 거래 목록 한 페이지 */
    public TransactionPage search(TransactionSearch search) {
        if (search.getPage() < 1) {
            search.setPage(1);
        }
        if (search.getSize() < 1 || search.getSize() > 100) {
            search.setSize(10);
        }

        List<Transaction> items = transactionMapper.findList(search);
        long totalCount = transactionMapper.count(search);
        int totalPages = (int) Math.ceil((double) totalCount / search.getSize());
        return new TransactionPage(items, search.getPage(), search.getSize(), totalCount, totalPages);
    }

    public Transaction findOne(Long userId, Long id) {
        return getOwned(userId, id);
    }

    public Transaction create(Long userId, TransactionRequest request) {
        checkReferences(userId, request);

        Transaction transaction = new Transaction();
        transaction.setUserId(userId);
        copyFields(request, transaction);
        transactionMapper.insert(transaction);
        return transactionMapper.findById(transaction.getId());   // 카테고리 이름 등을 채워서 돌려줘요
    }

    public Transaction update(Long userId, Long id, TransactionRequest request) {
        Transaction transaction = getOwned(userId, id);
        checkReferences(userId, request);

        copyFields(request, transaction);
        transactionMapper.update(transaction);
        return transactionMapper.findById(id);
    }

    public void delete(Long userId, Long id) {
        getOwned(userId, id);
        transactionMapper.delete(id);
    }

    /** 내 거래 내역이 맞는지 확인 (다른 사람 거래를 고치거나 지우지 못하게) */
    private Transaction getOwned(Long userId, Long id) {
        Transaction transaction = transactionMapper.findById(id);
        if (transaction == null || !transaction.getUserId().equals(userId)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "거래 내역을 찾을 수 없습니다.");
        }
        return transaction;
    }

    /** 고른 카테고리·결제수단이 내 것인지, 수입/지출 종류가 맞는지 확인 */
    private void checkReferences(Long userId, TransactionRequest request) {
        Category category = categoryService.getOwned(userId, request.categoryId());
        if (!category.getType().equals(request.type())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "수입/지출 종류와 카테고리 종류가 다릅니다.");
        }
        paymentMethodService.getOwned(userId, request.paymentMethodId());
    }

    private void copyFields(TransactionRequest request, Transaction transaction) {
        transaction.setType(request.type());
        transaction.setAmount(request.amount());
        transaction.setTransactionDate(request.transactionDate());
        transaction.setCategoryId(request.categoryId());
        transaction.setPaymentMethodId(request.paymentMethodId());
        transaction.setMemo(request.memo());
    }
}