package com.springboot.lotterysystem.Controller.Result;

import lombok.Data;

import java.util.List;

@Data
public class GetActivityListResult {
    private int total;
    private List<ActivityInfo> records;

    @Data
    public static class ActivityInfo{
        private Long activityId;
        private String activityName;
        private String description;
        //活动是否有效
        private boolean valid;
    }
}
