package com.whut.lostfound.mapper;

import com.whut.lostfound.entity.Claim;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ClaimMapper {

    @Insert("insert into claim(lost_item_id, found_item_id, applicant_id, owner_id, message, status, create_time, update_time) " +
            "values(#{lostItemId}, #{foundItemId}, #{applicantId}, #{ownerId}, #{message}, 0, now(), now())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Claim claim);

    @Select("select * from claim where id = #{id}")
    @Results(id = "claimMap", value = {
        @Result(property = "id", column = "id"),
        @Result(property = "lostItemId", column = "lost_item_id"),
        @Result(property = "foundItemId", column = "found_item_id"),
        @Result(property = "applicantId", column = "applicant_id"),
        @Result(property = "ownerId", column = "owner_id"),
        @Result(property = "message", column = "message"),
        @Result(property = "status", column = "status"),
        @Result(property = "createTime", column = "create_time"),
        @Result(property = "updateTime", column = "update_time")
    })
    Claim findById(Long id);

    @Select("select c.*, l.title as lost_title, f.title as found_title, u.nickname as applicant_name " +
            "from claim c " +
            "left join lost_item l on c.lost_item_id = l.id " +
            "left join found_item f on c.found_item_id = f.id " +
            "left join user u on c.applicant_id = u.id " +
            "where c.applicant_id = #{userId} order by c.create_time desc")
    @Results(id = "claimDetailMap", value = {
        @Result(property = "id", column = "id"),
        @Result(property = "lostItemId", column = "lost_item_id"),
        @Result(property = "foundItemId", column = "found_item_id"),
        @Result(property = "applicantId", column = "applicant_id"),
        @Result(property = "ownerId", column = "owner_id"),
        @Result(property = "message", column = "message"),
        @Result(property = "status", column = "status"),
        @Result(property = "createTime", column = "create_time"),
        @Result(property = "updateTime", column = "update_time"),
        @Result(property = "lostTitle", column = "lost_title"),
        @Result(property = "foundTitle", column = "found_title"),
        @Result(property = "applicantName", column = "applicant_name")
    })
    List<Claim> findByApplicantId(Long userId);

    @Select("select c.*, l.title as lost_title, f.title as found_title, u.nickname as applicant_name " +
            "from claim c " +
            "left join lost_item l on c.lost_item_id = l.id " +
            "left join found_item f on c.found_item_id = f.id " +
            "left join user u on c.applicant_id = u.id " +
            "where c.owner_id = #{userId} order by c.create_time desc")
    @ResultMap("claimDetailMap")
    List<Claim> findByOwnerId(Long userId);

    @Update("update claim set status = #{status}, update_time = now() where id = #{id}")
    void updateStatus(@Param("id") Long id, @Param("status") Integer status);
}
