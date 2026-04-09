package com.springboot.lotterysystem.Service.DTO;

import com.springboot.lotterysystem.Service.Enum.UserIdentityEnum;
import lombok.Data;

@Data
public class UserLoginDTO {
    //JWT令牌
    private String token;
    //身份标识
    private UserIdentityEnum identity;
}
