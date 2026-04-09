package com.springboot.lotterysystem.Controller.Param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreatePrizeParam {
    //奖品名
    @NotBlank(message = "奖品命不能为空!")
    private String prizeName;
    //奖品描述
    private String description;
    //奖品价格
    @NotNull(message = "价格不能为空!")
    private BigDecimal price;
}
