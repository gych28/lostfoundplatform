package com.whut.lostfound.mapper;

import com.whut.lostfound.entity.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper {
    @Select("select * from user where id = #{id}")
    User findById(Long id);
    
    @Select("select * from user where username = #{username}")
    User findByUsername(String username);
    
    @Insert("insert into user (username, password, nickname, phone, email) values (#{username}, #{password}, #{nickname}, #{phone}, #{email})")
    int insert(User user);
}
