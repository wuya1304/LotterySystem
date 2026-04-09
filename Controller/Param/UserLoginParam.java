package com.springboot.lotterysystem.Controller.Param;

import com.springboot.lotterysystem.Service.Enum.UserIdentityEnum;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

//用户登录请求参数
@Data
public class UserLoginParam {
    @NotBlank(message = "手机或邮箱不能为空!")
    private String loginName;
    @NotBlank(message = "密码不能为空!")
    private String password;
    /**
     * 强制某身份登录,不填写则不限制身份.
     * @see UserIdentityEnum#name()
     */
    private String mandatoryIdentity;
}
