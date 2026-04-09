package com.springboot.lotterysystem.Dao.DataObject;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class ActivityUserDO extends BaseDO{
    //活动id
    private Long activityId;
    //人员id
    private Long userId;
    //人员姓名
    private String userName;
    //人员状态
    private String status;
}
