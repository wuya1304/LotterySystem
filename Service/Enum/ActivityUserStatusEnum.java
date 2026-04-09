package com.springboot.lotterysystem.Service.Enum;

import lombok.Getter;

@Getter
public enum ActivityUserStatusEnum {
    INIT(1,"初始化"),
    COMPLETED(2,"该人员已被抽取");

    ActivityUserStatusEnum(int code, String message) {
        this.code = code;
        this.message = message;
    }

    private final int code;
    private final String message;

    public static ActivityUserStatusEnum forName(String name) {
        for (ActivityUserStatusEnum statusEnum : ActivityUserStatusEnum.values()){
            if (statusEnum.name().equals(name)){
                return statusEnum;
            }
        }
        return null;
    }

}
