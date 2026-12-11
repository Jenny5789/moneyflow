package com.demo2.mapper;

import com.demo2.domain.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 회원 SQL. 실제 SQL은 resources/mapper/UserMapper.xml 에 있어요.
 * (인터페이스 메서드 이름 = XML의 id)
 */
@Mapper
public interface UserMapper {

    User findByEmail(String email);

    int countByEmail(String email);

    void insert(User user);
}