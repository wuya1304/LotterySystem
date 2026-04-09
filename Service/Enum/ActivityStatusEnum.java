package com.springboot.lotterysystem.Service.Enum;

import lombok.Getter;

@Getter
public enum ActivityStatusEnum {
    RUNNING(1,"活动进行中"),
    COMPLETED(2,"活动已完成");

    ActivityStatusEnum(int code, String message) {
        this.code = code;
        this.message = message;
    }

    private final int code;
    private final String message;

    public static ActivityStatusEnum forName(String name) {
        for (ActivityStatusEnum statusEnum : ActivityStatusEnum.values()){
            if (statusEnum.name().equals(name)){
                return statusEnum;
            }
        }
        return null;
    }

}
