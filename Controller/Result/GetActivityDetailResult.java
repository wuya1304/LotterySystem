package com.springboot.lotterysystem.Controller.Result;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class GetActivityDetailResult {
    //活动信息
    private Long activityId;
    private String activityName;
    private String desc;
    private boolean valid;
    //奖品信息 List
    private List<Prize> prizes;
    //人员信息 List
    private List<User> users;

    @Data
    public static class Prize {
        private Long prizeId;
        private String name;
        private String description;
        //价格
        private BigDecimal price;
        private String imageUrl;
        //奖品等级
        private String prizeTierName;
        private Long prizeAmount;
        //奖品状态
        private boolean valid;
    }

    @Data
    public static class User {
        private Long userId;
        private String userName;
        private boolean valid;
    }
}
