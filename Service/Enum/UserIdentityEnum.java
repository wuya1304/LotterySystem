package com.springboot.lotterysystem.Service.Enum;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 用户身份枚举类
 */
@Getter
@AllArgsConstructor
public enum UserIdentityEnum {
    ADMIN("管理员"),
    NORMAL("普通用户");

    private final String message;

    //判断传入身份信息是否存在
    public static UserIdentityEnum forName(String name) {
        for (UserIdentityEnum e : UserIdentityEnum.values()) {
            if (e.name().equalsIgnoreCase(name)) {
                return e;
            }
        }
        return null;
    }
}
