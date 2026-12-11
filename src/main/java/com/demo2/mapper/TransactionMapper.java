package com.demo2.mapper;

import com.demo2.domain.Transaction;
import com.demo2.dto.TransactionSearch;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface TransactionMapper {

    List<Transaction> findList(TransactionSearch search);

    long count(TransactionSearch search);

    Transaction findById(Long id);

    void insert(Transaction transaction);

    void update(Transaction transaction);

    void delete(Long id);
}