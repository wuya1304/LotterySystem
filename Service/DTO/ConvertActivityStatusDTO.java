package com.springboot.lotterysystem.Service.DTO;

import com.springboot.lotterysystem.Service.Enum.ActivityPrizeStatusEnum;
import com.springboot.lotterysystem.Service.Enum.ActivityStatusEnum;
import com.springboot.lotterysystem.Service.Enum.ActivityUserStatusEnum;
import lombok.Data;

import java.util.List;

@Data
public class ConvertActivityStatusDTO {
    private Long activityId;
    //活动目标状态
    private ActivityStatusEnum targetActivityStatus;
    private Long prizeId;
    //奖品目标状态
    private ActivityPrizeStatusEnum targetPrizeStatus;
    private List<Long> userIds;
    //人员目标状态
    private ActivityUserStatusEnum targetUserStatus;
}
