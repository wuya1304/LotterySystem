package com.springboot.lotterysystem.Service.Enum;

import lombok.Getter;

@Getter
public enum ActivityPrizeTiersEnum {
    FIRST_PRIZE(1,"一等奖"),
    SECOND_PRIZE(2,"二等奖"),
    THIRD_PRIZE(3,"三等奖");

    ActivityPrizeTiersEnum(int code, String message) {
        this.code = code;
        this.message = message;
    }

    private final int code;
    private final String message;

    public static ActivityPrizeTiersEnum forName(String name) {
        for (ActivityPrizeTiersEnum statusEnum : ActivityPrizeTiersEnum.values()){
            if (statusEnum.name().equals(name)){
                return statusEnum;
            }
        }
        return null;
    }
}
