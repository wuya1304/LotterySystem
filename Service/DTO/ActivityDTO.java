package com.springboot.lotterysystem.Service.DTO;

import com.springboot.lotterysystem.Service.Enum.ActivityStatusEnum;
import lombok.Data;

@Data
public class ActivityDTO {
    private Long id;
    private String activityName;
    private String description;
    //活动是否有效
    private ActivityStatusEnum status;

    //判断活动是否有效
    public boolean valid(){
        return status.equals(ActivityStatusEnum.RUNNING);
    }
}
