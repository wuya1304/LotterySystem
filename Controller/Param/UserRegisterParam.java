package com.springboot.lotterysystem.Controller.Param;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
//用户注册请求参数
public class UserRegisterParam {
    @NotBlank(message = "姓名不能为空!")
    private String name;
    @NotBlank(message = "邮箱不能为空！")
    private String mail;
    @NotBlank(message = "电话不能为空！")
    private String phoneNumber;
    private String password;
    @NotBlank(message = "身份信息不能为空！")
    private String identity;
}
