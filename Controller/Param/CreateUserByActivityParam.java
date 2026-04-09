package com.springboot.lotterysystem.Controller.Param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateUserByActivityParam {
    //活动关联的人员id
    @NotNull(message = "活动关联的人员id不能为空")
    private Long userId;
    //活动关联的人员姓名
    @NotBlank(message = "活动关联的人员姓名不能为空")
    private String userName;
}
