package com.springboot.lotterysystem.Controller.Param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;


@Data
public class CreatePrizeByActivityParam {
    //活动关联的奖品id
    @NotNull(message = "活动关联的奖品id不能为空")
    private Long prizeId;
    //奖品数量
    @NotNull(message = "奖品数量不能为空")
    private Long prizeAmount;
    //奖品等级
    @NotBlank(message = "奖品等级不能为空")
    private String prizeTiers;
}
