package com.whut.lostfound.mapper;

import com.whut.lostfound.entity.LostItem;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface LostItemMapper {
    @Select("select * from lost_item where id = #{id}")
    @Results({
        @Result(property = "id", column = "id"),
        @Result(property = "title", column = "title"),
        @Result(property = "content", column = "content"),
        @Result(property = "lostTime", column = "lost_time"),
        @Result(property = "lostPlace", column = "lost_place"),
        @Result(property = "userId", column = "user_id"),
        @Result(property = "status", column = "status"),
        @Result(property = "imageUrl", column = "image_url"),
        @Result(property = "createTime", column = "create_time"),
        @Result(property = "updateTime", column = "update_time")
    })
    LostItem findById(Long id);

    @Select("select * from lost_item order by create_time desc")
    @Results({
        @Result(property = "id", column = "id"),
        @Result(property = "title", column = "title"),
        @Result(property = "content", column = "content"),
        @Result(property = "lostTime", column = "lost_time"),
        @Result(property = "lostPlace", column = "lost_place"),
        @Result(property = "userId", column = "user_id"),
        @Result(property = "status", column = "status"),
        @Result(property = "imageUrl", column = "image_url"),
        @Result(property = "createTime", column = "create_time"),
        @Result(property = "updateTime", column = "update_time")
    })
    List<LostItem> findAll();

    @Insert("insert into lost_item(title, content, lost_time, lost_place, user_id, status, image_url, create_time, update_time) values(#{title}, #{content}, #{lostTime}, #{lostPlace}, #{userId}, #{status}, #{imageUrl}, now(), now())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(LostItem lostItem);

    @Update("update lost_item set title = #{title}, content = #{content}, lost_time = #{lostTime}, lost_place = #{lostPlace}, status = #{status}, image_url = #{imageUrl}, update_time = now() where id = #{id}")
    void update(LostItem lostItem);

    @Delete("delete from lost_item where id = #{id}")
    void delete(Long id);

    @Select("select * from lost_item where title like concat('%', #{keyword}, '%') or content like concat('%', #{keyword}, '%') or lost_place like concat('%', #{keyword}, '%') order by create_time desc")
    @Results({
        @Result(property = "id", column = "id"),
        @Result(property = "title", column = "title"),
        @Result(property = "content", column = "content"),
        @Result(property = "lostTime", column = "lost_time"),
        @Result(property = "lostPlace", column = "lost_place"),
        @Result(property = "userId", column = "user_id"),
        @Result(property = "status", column = "status"),
        @Result(property = "imageUrl", column = "image_url"),
        @Result(property = "createTime", column = "create_time"),
        @Result(property = "updateTime", column = "update_time")
    })
    List<LostItem> search(String keyword);

    @Select("select * from lost_item where status = #{status} order by create_time desc")
    @Results({
        @Result(property = "id", column = "id"),
        @Result(property = "title", column = "title"),
        @Result(property = "content", column = "content"),
        @Result(property = "lostTime", column = "lost_time"),
        @Result(property = "lostPlace", column = "lost_place"),
        @Result(property = "userId", column = "user_id"),
        @Result(property = "status", column = "status"),
        @Result(property = "imageUrl", column = "image_url"),
        @Result(property = "createTime", column = "create_time"),
        @Result(property = "updateTime", column = "update_time")
    })
    List<LostItem> findByStatus(Integer status);
}
