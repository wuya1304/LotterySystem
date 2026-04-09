package com.springboot.lotterysystem.Dao.Mapper;

import com.springboot.lotterysystem.Dao.DataObject.ActivityUserDO;
import com.springboot.lotterysystem.Service.Enum.ActivityUserStatusEnum;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ActivityUserMapper {
    /**
     * 批量插入
     * @param activityUserDOList
     * @return
     */
    @Insert("<script>" +
            " insert into activity_user (activity_id, user_id, user_name, status)" +
            " values <foreach collection = 'items' item='item' index='index' separator=','>" +
            " (#{item.activityId}, #{item.userId}, #{item.userName}, #{item.status})" +
            " </foreach>" +
            " </script>")
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int batchInsert(@Param("items") List<ActivityUserDO> activityUserDOList);

    @Select("select * from activity_user where activity_id = #{activityId}")
    List<ActivityUserDO> selectByActivityId(@Param("activityId") Long id);

    @Select("<script>" +
            " select * from activity_user" +
            " where activity_id = #{activityId}" +
            " and user_id in" +
            " <foreach collection='ids' item='id' open='(' separator=',' close=')' >" +
            " #{id}" +
            " </foreach>" +
            " </script>")
    List<ActivityUserDO> selectByAUIds(@Param("activityId") Long activityId,@Param("ids") List<Long> userIds);

    @Update("<script>" +
            " Update activity_user set status = #{status}" +
            " where activity_id = #{activityId}" +
            " and user_id in" +
            " <foreach collection='ids' item='id' open='(' separator=',' close=')' >" +
            " #{id}" +
            " </foreach>" +
            " </script>")
    void updateStatus(@Param("activityId") Long activityId,
                      @Param("ids") List<Long> userIds,
                      @Param("status") ActivityUserStatusEnum targetUserStatus);
}
