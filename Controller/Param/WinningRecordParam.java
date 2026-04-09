package com.springboot.lotterysystem.Controller.Param;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class WinningRecordParam {
    //活动id  必传
    @NotNull(message = "活动id不能为空")
    private Long activityId;
    private Long prizeId;
}
