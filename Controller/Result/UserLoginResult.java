package com.springboot.lotterysystem.Controller.Result;

import lombok.Data;

//用户登录响应
@Data
public class UserLoginResult {
    //JWT令牌
    private String token;
    //身份标识
    private String identity;
}
