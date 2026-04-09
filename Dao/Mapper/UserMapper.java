package com.springboot.lotterysystem.Dao.Mapper;

import com.springboot.lotterysystem.Controller.Param.DrawPrizeParam;
import com.springboot.lotterysystem.Dao.DataObject.Encrypt;
import com.springboot.lotterysystem.Dao.DataObject.UserDo;
import com.springboot.lotterysystem.Service.DTO.UserListDTO;
import com.springboot.lotterysystem.Service.Enum.UserIdentityEnum;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface UserMapper {
    //统计邮箱绑定的人数
    @Select("select count(*) from user where email = #{email}")
    Integer countByMail(@Param("email") String email);

    //统计手机号使用的人数
    @Select("select count(*) from user where phone_number = #{phoneNumber}")
    Integer countByPhone(@Param("phoneNumber") Encrypt phoneNumber);

    //插入user
    @Options(useGeneratedKeys = true,keyProperty = "id",keyColumn = "id")
    @Insert("insert into user(user_name,email,phone_number,password,identity)" +
            " values(#{userName},#{email},#{phoneNumber},#{password},#{identity}) ")
    void insertUser(UserDo user);

    @Select("select * from user where phone_number = #{phoneNumber}")
    UserDo selectByPhoneNumber(@Param("phoneNumber") Encrypt loginName);
    @Select("select * from user where email = #{email}")
    UserDo selectByMail(@Param("email")String loginName);

    @Select("select * from user where identity = #{identity}")
    List<UserListDTO> selectByIdentity(@Param("identity") String identity);

    @Select("select * from user")
    List<UserListDTO> selectAll();

    @Select("<script>" +
            " select id from user" +
            " where id in" +
            " <foreach item='id' collection='ids' open='(' separator=',' close=')'>" +
            " #{id}" +
            " </foreach>" +
            " </script>")
    List<Long> selectExistByIds(@Param("ids") List<Long> userIds);

    @Select("<script>" +
            " select * from user" +
            " where id in" +
            " <foreach item='id' collection='ids' open='(' separator=',' close=')'>" +
            " #{id}" +
            " </foreach>" +
            " </script>")
    List<UserDo> selectByIds(@Param("ids") List<Long> ids);
}
