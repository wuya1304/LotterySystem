package com.springboot.lotterysystem.Service.DTO;

import com.springboot.lotterysystem.Service.Enum.ActivityPrizeStatusEnum;
import com.springboot.lotterysystem.Service.Enum.ActivityPrizeTiersEnum;
import com.springboot.lotterysystem.Service.Enum.ActivityStatusEnum;
import com.springboot.lotterysystem.Service.Enum.ActivityUserStatusEnum;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

//一个活动包含的所有信息
@Data
public class ActivityDetailDTO {
    //活动信息
    private Long activityId;
    private String activityName;
    private String desc;
    private ActivityStatusEnum status;

    public boolean valid(){
        return status.equals(ActivityStatusEnum.RUNNING);
    }

    //奖品信息 List
    private List<PrizeDTO> prizeDTOList;
    //人员信息 List
    private List<UserDTO> UserDTOList;

    @Data
    public static class PrizeDTO {
        private Long id;
        private String name;
        private String description;
        //价格
        private BigDecimal price;
        private String imageUrl;
        //奖品等级
        private ActivityPrizeTiersEnum tiers;
        private Long prizeAmount;
        //奖品状态
        private ActivityPrizeStatusEnum status;

        public boolean valid(){
            return status.equals(ActivityPrizeStatusEnum.INIT);
        }
    }

    @Data
    public static class UserDTO {
        private Long userId;
        private String userName;
        private ActivityUserStatusEnum status;

        public boolean valid(){
            return status.equals(ActivityUserStatusEnum.INIT);
        }
    }
}
