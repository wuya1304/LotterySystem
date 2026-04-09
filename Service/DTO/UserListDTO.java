package com.springboot.lotterysystem.Service.DTO;

import com.springboot.lotterysystem.Service.Enum.UserIdentityEnum;
import lombok.Data;

@Data
public class UserListDTO {
    private int id;
    private String userName;
    private String identity;
}
