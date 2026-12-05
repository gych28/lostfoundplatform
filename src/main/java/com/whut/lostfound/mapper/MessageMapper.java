package com.whut.lostfound.mapper;

import com.whut.lostfound.entity.Message;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface MessageMapper {
    @Select("select * from message where user_id = #{userId} order by create_time desc")
    List<Message> findByUserId(Long userId);
    
    @Select("select * from message where user_id = #{userId} and status = 0 order by create_time desc")
    List<Message> findUnreadByUserId(Long userId);
    
    @Insert("insert into message(user_id, type, content, status, create_time, update_time) values(#{userId}, #{type}, #{content}, #{status}, now(), now())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Message message);
    
    @Update("update message set status = 1 where id = #{id}")
    void markAsRead(Long id);
    
    @Update("update message set status = 1 where user_id = #{userId}")
    void markAllAsRead(Long userId);
}
