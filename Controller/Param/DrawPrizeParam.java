package com.springboot.lotterysystem.Controller.Param;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class DrawPrizeParam {
    @NotNull(message = "活动id不能为空")
    private Long activityId;
    @NotNull(message = "奖品id不能为空")
    private Long prizeId;
    //中奖时间
    @NotNull(message = "中奖时间不能为空")
    private Date winningTime;
    //中奖人员列表
    @NotEmpty(message = "中奖人员不能为空")
    @Valid
    private List<Winner> winnerList;

    @Data
    public static class Winner{
        @NotNull(message = "中奖人员不能为空")
        private Long userId;
        @NotBlank(message = "中奖人员姓名不能为空")
        private String userName;
    }
}
