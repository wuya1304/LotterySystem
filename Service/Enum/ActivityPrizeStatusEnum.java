package com.springboot.lotterysystem.Service.Enum;

import lombok.Getter;

@Getter
public enum ActivityPrizeStatusEnum {
    INIT(1,"初始化"),
    COMPLETED(2,"奖品已被抽取");

    ActivityPrizeStatusEnum(int code, String message) {
        this.code = code;
        this.message = message;
    }

    private final int code;
    private final String message;

    public static ActivityPrizeStatusEnum forName(String name) {
        for (ActivityPrizeStatusEnum statusEnum : ActivityPrizeStatusEnum.values()){
            if (statusEnum.name().equals(name)){
                return statusEnum;
            }
        }
        return null;
    }
}
