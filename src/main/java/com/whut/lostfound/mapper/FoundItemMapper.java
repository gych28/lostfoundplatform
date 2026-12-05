package com.whut.lostfound.mapper;

import com.whut.lostfound.entity.FoundItem;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface FoundItemMapper {

    @Select("select * from found_item where id = #{id}")
    @Results(id = "foundItemMap", value = {
        @Result(property = "id", column = "id"),
        @Result(property = "title", column = "title"),
        @Result(property = "content", column = "content"),
        @Result(property = "foundTime", column = "found_time"),
        @Result(property = "foundPlace", column = "found_place"),
        @Result(property = "userId", column = "user_id"),
        @Result(property = "status", column = "status"),
        @Result(property = "imageUrl", column = "image_url"),
        @Result(property = "createTime", column = "create_time"),
        @Result(property = "updateTime", column = "update_time")
    })
    FoundItem findById(Long id);

    @Select("select * from found_item order by create_time desc")
    @ResultMap("foundItemMap")
    List<FoundItem> findAll();

    @Insert("insert into found_item(title, content, found_time, found_place, user_id, status, image_url, create_time, update_time) values(#{title}, #{content}, #{foundTime}, #{foundPlace}, #{userId}, #{status}, #{imageUrl}, now(), now())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(FoundItem foundItem);

    @Update("update found_item set title = #{title}, content = #{content}, found_time = #{foundTime}, found_place = #{foundPlace}, status = #{status}, image_url = #{imageUrl}, update_time = now() where id = #{id}")
    void update(FoundItem foundItem);

    @Delete("delete from found_item where id = #{id}")
    void delete(Long id);

    @Select("select * from found_item where title like concat('%', #{keyword}, '%') or content like concat('%', #{keyword}, '%') or found_place like concat('%', #{keyword}, '%') order by create_time desc")
    @ResultMap("foundItemMap")
    List<FoundItem> search(String keyword);

    @Select("select * from found_item where status = #{status} order by create_time desc")
    @ResultMap("foundItemMap")
    List<FoundItem> findByStatus(Integer status);
}
