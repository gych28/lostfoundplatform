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
    Claim findById(Long id);

    @Select("select c.*, l.title as lost_title, f.title as found_title, u.nickname as applicant_name " +
            "from claim c " +
            "left join lost_item l on c.lost_item_id = l.id " +
            "left join found_item f on c.found_item_id = f.id " +
            "left join user u on c.applicant_id = u.id " +
            "where c.applicant_id = #{userId} order by c.create_time desc")
    List<Claim> findByApplicantId(Long userId);

    @Select("select c.*, l.title as lost_title, f.title as found_title, u.nickname as applicant_name " +
            "from claim c " +
            "left join lost_item l on c.lost_item_id = l.id " +
            "left join found_item f on c.found_item_id = f.id " +
            "left join user u on c.applicant_id = u.id " +
            "where c.owner_id = #{userId} order by c.create_time desc")
    List<Claim> findByOwnerId(Long userId);

    @Update("update claim set status = #{status}, update_time = now() where id = #{id}")
    void updateStatus(@Param("id") Long id, @Param("status") Integer status);
}
