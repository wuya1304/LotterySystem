package com.springboot.lotterysystem.Controller.Result;

import com.springboot.lotterysystem.Dao.DataObject.PrizeDO;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class PrizeListResult {
    //数据总量
    int total;
    //当前列表
    List<PrizeInfo> records;

    @Data
    public static class PrizeInfo{
        private Long prizeId;
        private String prizeName;
        private String description;
        private BigDecimal price;
        private String imageUrl;

    }
}
