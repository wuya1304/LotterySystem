package com.springboot.lotterysystem.Dao.Mapper;

import com.springboot.lotterysystem.Dao.DataObject.PrizeDO;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface PrizeMapper {
    @Insert("insert into prize (name, image_url, price, description)" +
            " values (#{name}, #{imageUrl}, #{price}, #{description})")
    @Options(useGeneratedKeys = true, keyColumn = "id", keyProperty = "id")
    void insert(PrizeDO prizeDO);

    @Select("select count(1) from prize")
    Integer countAll();

    @Select("select * from prize order by id desc limit #{offset},#{pageSize}")
    List<PrizeDO> selectByPage(@Param("offset") Integer offset, @Param("pageSize") Integer pageSize);

    @Select("<script>" +
            " select id from prize" +
            " where id in" +
            " <foreach item='id' collection='ids' open='(' separator=',' close=')'>" +
            " #{id}" +
            " </foreach>" +
            " </script>")
    List<Long> selectExistByIds(@Param("ids") List<Long> prizeIds);

    @Select("<script>" +
            " select * from prize" +
            " where id in" +
            " <foreach item='id' collection='ids' open='(' separator=',' close=')'>" +
            " #{id}" +
            " </foreach>" +
            " </script>")
    List<PrizeDO> selectByIds(@Param("ids") List<Long> prizeIds);

    @Select("select * from prize where id = #{id}")
    PrizeDO selectById(@Param("id") Long prizeId);
}
